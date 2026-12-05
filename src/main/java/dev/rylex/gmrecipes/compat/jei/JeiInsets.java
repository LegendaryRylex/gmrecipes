package dev.rylex.gmrecipes.compat.jei;

record JeiInsets(int top, int right, int bottom, int left) {

    static final JeiInsets NONE = new JeiInsets(0, 0, 0, 0);

    static JeiInsets top(int top) {
        return new JeiInsets(top, 0, 0, 0);
    }
}
