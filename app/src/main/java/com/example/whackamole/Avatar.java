package com.example.whackamole;

enum Avatar {
    GREY(R.drawable.img_grey_mole),
    BLUE(R.drawable.img_blue_mole),
    ORANGE(R.drawable.img_orange_mole),
    GREEN(R.drawable.img_green_mole),
    PURPLE(R.drawable.img_purple_mole),
    PINK(R.drawable.img_pink_mole);

    private final int drawableId;

    Avatar(int drawableId) {
        this.drawableId = drawableId;
    }

    int getDrawableId() {
        return drawableId;
    }

    static Avatar fromKey(String key) {
        try {
            return valueOf(key);
        } catch (IllegalArgumentException unknownAvatar) {
            return GREY;
        }
    }
}
