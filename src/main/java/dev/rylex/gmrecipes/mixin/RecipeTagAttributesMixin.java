package dev.rylex.gmrecipes.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.rylex.gmrecipes.guide.RecipeTagScope;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.RecipeCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RecipeCompiler.class)
abstract class RecipeTagAttributesMixin {

    @WrapMethod(method = "compile")
    private void gmrecipes$keepTagAttributes(
            PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el, Operation<Void> original) {
        RecipeTagScope.within(
                el.getAttributeString("scale", ""),
                el.getAttributeString("viewer", ""),
                () -> original.call(compiler, parent, el));
    }
}
