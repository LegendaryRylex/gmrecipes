package dev.rylex.gmrecipes.client.check;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.rylex.gmrecipes.GmRecipes;
import dev.rylex.gmrecipes.client.check.RecipeCoverage.Kind;
import dev.rylex.gmrecipes.guide.GmRecipeMappings;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.compiler.ParsedGuidePage;
import guideme.internal.screen.GuideScreen;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = GmRecipes.MOD_ID, value = Dist.CLIENT)
public final class GuideCheck {
    private static final long BUDGET_NANOS = 20_000_000L;
    private static final int CHAT_LINES = 12;
    private static final String REPORT = "gmrecipes-guide-check.txt";

    private static Job job;
    private static Runnable nextTick;

    private GuideCheck() {}

    private record Entry(Guide guide, ResourceLocation page) {}

    private record Finding(Guide guide, ResourceLocation page, PageRecipes.Problem problem) {}

    private static final class Job {
        private final Deque<Entry> queue = new ArrayDeque<>();
        private final List<Finding> findings = new ArrayList<>();
        private final PageRecipes checker;
        private final Map<Guide, RecipeCoverage<ResourceLocation>> coverage = new HashMap<>();
        private final Set<ResourceLocation> shared;
        private final int guides;
        private final int pages;

        private Job(List<Guide> guides, PageRecipes checker) {
            this.checker = checker;
            this.shared = ForeignMappings.shared();
            guides.stream()
                    .sorted(Comparator.comparing(guide -> guide.getId().toString()))
                    .forEach(guide -> guide.getPages().stream()
                            .map(ParsedGuidePage::getId)
                            .sorted(Comparator.comparing(ResourceLocation::toString))
                            .forEach(page -> queue.add(new Entry(guide, page))));
            this.guides = guides.size();
            this.pages = queue.size();
        }

        private boolean step() {
            long end = System.nanoTime() + BUDGET_NANOS;
            while (!queue.isEmpty() && System.nanoTime() < end) {
                Entry entry = queue.poll();
                try {
                    for (PageRecipes.Problem problem :
                            checker.find(entry.guide().getParsedPage(entry.page()), coverage(entry.guide()))) {
                        findings.add(new Finding(entry.guide(), entry.page(), problem));
                    }
                } catch (RuntimeException | LinkageError e) {
                    findings.add(new Finding(
                            entry.guide(),
                            entry.page(),
                            new PageRecipes.Problem(
                                    0, Kind.PAGE_FAILED, entry.page().toString(), null, e.toString())));
                }
            }
            return queue.isEmpty();
        }

        private RecipeCoverage<ResourceLocation> coverage(Guide guide) {
            return coverage.computeIfAbsent(guide, ignored -> {
                Set<ResourceLocation> renderers = new HashSet<>(GmRecipeMappings.rendererCoverage());
                renderers.addAll(shared);
                renderers.addAll(ForeignMappings.forGuide(guide));
                return new RecipeCoverage<>(renderers, GmRecipeMappings.fallbackCoverage());
            });
        }
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        if (nextTick != null) {
            Runnable action = nextTick;
            nextTick = null;
            action.run();
        }
        if (job != null && Minecraft.getInstance().level == null) {
            job = null;
        }
        if (job != null && job.step()) {
            Job finished = job;
            job = null;
            report(finished);
        }
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        SuggestionProvider<CommandSourceStack> guideIds =
                (context, builder) -> SharedSuggestionProvider.suggestResource(
                        Guides.getAll().stream().map(Guide::getId), builder);
        dispatcher.register(Commands.literal(GmRecipes.MOD_ID)
                .then(Commands.literal("check")
                        .executes(context -> start(context, List.copyOf(Guides.getAll())))
                        .then(Commands.argument("guide", ResourceLocationArgument.id())
                                .suggests(guideIds)
                                .executes(context -> {
                                    ResourceLocation id = ResourceLocationArgument.getId(context, "guide");
                                    Guide guide = Guides.getById(id);
                                    if (guide == null) {
                                        context.getSource()
                                                .sendFailure(Component.translatable(
                                                        "gmrecipes.check.no_guide", id.toString()));
                                        return 0;
                                    }
                                    return start(context, List.of(guide));
                                })))
                .then(Commands.literal("open")
                        .then(Commands.argument("guide", ResourceLocationArgument.id())
                                .suggests(guideIds)
                                .then(Commands.argument("page", StringArgumentType.greedyString())
                                        .executes(GuideCheck::open)))));
    }

    private static int start(CommandContext<CommandSourceStack> context, List<Guide> guides) {
        if (job != null) {
            context.getSource().sendFailure(Component.translatable("gmrecipes.check.busy"));
            return 0;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            context.getSource().sendFailure(Component.translatable("gmrecipes.check.no_world"));
            return 0;
        }
        GmRecipeMappings.ensureCollected();
        job = new Job(guides, new PageRecipes(minecraft.level.getRecipeManager(), minecraft.level.registryAccess()));
        context.getSource().sendSystemMessage(Component.translatable("gmrecipes.check.started", job.pages, job.guides));
        return Math.max(job.pages, 1);
    }

    private static int open(CommandContext<CommandSourceStack> context) {
        ResourceLocation guideId = ResourceLocationArgument.getId(context, "guide");
        Guide guide = Guides.getById(guideId);
        ResourceLocation page = ResourceLocation.tryParse(StringArgumentType.getString(context, "page"));
        if (guide == null || page == null || !guide.pageExists(page)) {
            context.getSource().sendFailure(Component.translatable("gmrecipes.check.no_page"));
            return 0;
        }
        nextTick = () -> Minecraft.getInstance().setScreen(GuideScreen.openNew(guide, PageAnchor.page(page)));
        return 1;
    }

    private static void report(Job finished) {
        Minecraft minecraft = Minecraft.getInstance();
        Path file = writeReport(minecraft, finished);
        if (minecraft.player == null) {
            return;
        }
        if (finished.findings.isEmpty()) {
            minecraft.player.sendSystemMessage(
                    Component.translatable("gmrecipes.check.clean", finished.pages, finished.guides)
                            .withStyle(ChatFormatting.GREEN));
            return;
        }
        Map<Kind, Integer> counts = counts(finished);
        long badPages = finished.findings.stream()
                .map(finding -> finding.guide().getId() + " " + finding.page())
                .distinct()
                .count();
        minecraft.player.sendSystemMessage(Component.translatable(
                        "gmrecipes.check.found", finished.findings.size(), badPages, finished.pages, finished.guides)
                .withStyle(ChatFormatting.RED));
        minecraft.player.sendSystemMessage(summary(counts).withStyle(ChatFormatting.GRAY));
        finished.findings.stream()
                .limit(CHAT_LINES)
                .forEach(finding -> minecraft.player.sendSystemMessage(line(finding)));
        if (file != null) {
            MutableComponent link = Component.translatable("gmrecipes.check.report", REPORT)
                    .withStyle(style -> style.withColor(ChatFormatting.AQUA)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent(
                                    ClickEvent.Action.OPEN_FILE,
                                    file.toAbsolutePath().toString())));
            minecraft.player.sendSystemMessage(link);
        }
    }

    private static Map<Kind, Integer> counts(Job finished) {
        Map<Kind, Integer> counts = new EnumMap<>(Kind.class);
        for (Kind kind : Kind.values()) {
            counts.put(kind, 0);
        }
        finished.findings.forEach(finding -> counts.merge(finding.problem().kind(), 1, Integer::sum));
        return counts;
    }

    private static MutableComponent summary(Map<Kind, Integer> counts) {
        return Component.translatable(
                "gmrecipes.check.summary",
                counts.get(Kind.MISSING_RECIPE),
                counts.get(Kind.NO_RECIPE_FOR_ITEM),
                counts.get(Kind.NO_RENDERER) + counts.get(Kind.GENERIC_FALLBACK_ONLY),
                counts.get(Kind.NO_RENDERER),
                counts.get(Kind.GENERIC_FALLBACK_ONLY),
                counts.get(Kind.PAGE_FAILED));
    }

    private static MutableComponent message(PageRecipes.Problem problem) {
        MutableComponent message = Component.translatable(
                "gmrecipes.check.kind." + problem.kind().key(),
                problem.id(),
                problem.type() == null ? "" : problem.type().toString());
        if (!problem.detail().isEmpty()) {
            message.append(" (" + problem.detail() + ")");
        }
        return message;
    }

    private static Component line(Finding finding) {
        String command = "/" + GmRecipes.MOD_ID + " open " + finding.guide().getId() + " " + finding.page();
        PageRecipes.Problem problem = finding.problem();
        MutableComponent hover = message(problem)
                .append("\n")
                .append(Component.translatable(
                                "gmrecipes.check.where", finding.guide().getId().toString(), problem.line())
                        .withStyle(ChatFormatting.GRAY));
        String place = problem.line() > 0
                ? finding.page() + ":" + problem.line()
                : finding.page().toString();
        return Component.literal(place)
                .withStyle(style -> style.withColor(ChatFormatting.YELLOW)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)))
                .append(Component.literal(": ").withStyle(ChatFormatting.WHITE))
                .append(message(problem).withStyle(ChatFormatting.WHITE));
    }

    private record TypeUse(Kind kind, int tags) {}

    private static Path writeReport(Minecraft minecraft, Job finished) {
        List<String> lines = new ArrayList<>();
        lines.add("GuideMe recipe check: " + finished.pages + " pages in " + finished.guides + " guides, "
                + finished.findings.size() + " problems");
        lines.add(summary(counts(finished)).getString());
        Guide current = null;
        ResourceLocation currentPage = null;
        Map<ResourceLocation, TypeUse> uncovered = new TreeMap<>();
        for (Finding finding : finished.findings) {
            if (finding.guide() != current) {
                current = finding.guide();
                currentPage = null;
                lines.add("");
                lines.add("Guide " + current.getId());
            }
            if (!finding.page().equals(currentPage)) {
                currentPage = finding.page();
                lines.add("  " + currentPage);
            }
            PageRecipes.Problem problem = finding.problem();
            lines.add("    line " + problem.line() + ": " + message(problem).getString());
            if (problem.kind().missingCompat() && problem.type() != null) {
                uncovered.merge(
                        problem.type(),
                        new TypeUse(problem.kind(), 1),
                        (kept, next) -> new TypeUse(kept.kind(), kept.tags() + 1));
            }
        }
        lines.add("");
        lines.add("Recipe types with no gmrecipes renderer: " + uncovered.size());
        uncovered.forEach((type, use) -> lines.add("  " + type + "  " + use.tags() + " tag(s)  "
                + Component.translatable("gmrecipes.check.case." + use.kind().key())
                        .getString() + "  mod: " + modName(type.getNamespace())));
        Path file = minecraft.gameDirectory.toPath().resolve("logs").resolve(REPORT);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            GmRecipes.LOGGER.warn("Could not write the guide check report to {}", file, e);
            return null;
        }
    }

    private static String modName(String namespace) {
        return ModList.get()
                .getModContainerById(namespace)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(namespace);
    }
}
