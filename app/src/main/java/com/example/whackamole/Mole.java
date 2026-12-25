package com.example.whackamole;

import android.widget.ImageView;

public final class Mole {
    private final int index;
    private final ImageView imageView;
    private boolean visible;

    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        setVisible(false);
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        imageView.setImageResource(visible ? R.drawable.img_with_mole : R.drawable.img_without_mole);
        imageView.setContentDescription(imageView.getResources().getString(
                visible ? R.string.mole_visible : R.string.mole_hole, index + 1));
    }
}
