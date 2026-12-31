package org.telegram.utils.glass;

import java.util.Objects;

public class GlassSettings {

    public final boolean isBlurEnabled;
    public final boolean isLiquidGlassEnabled;
    /** One Liquid Glass blur intensity (0-100, 50 = the stock radii) for every glass surface. */
    public final int blurIntensity;

    public GlassSettings(boolean isBlurEnabled, boolean isLiquidGlassEnabled) {
        this(isBlurEnabled, isLiquidGlassEnabled, 50);
    }

    public GlassSettings(boolean isBlurEnabled, boolean isLiquidGlassEnabled, int blurIntensity) {
        this.isBlurEnabled = isBlurEnabled;
        this.isLiquidGlassEnabled = isLiquidGlassEnabled;
        this.blurIntensity = Math.max(0, Math.min(100, blurIntensity));
    }

    /** Multiplier for the stock glass/frosted radii: 0 at 0%, 1 at 50%, 2 at 100%. */
    public float blurScale() {
        return blurIntensity / 50f;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof GlassSettings)) {
            return false;
        }
        GlassSettings settings = (GlassSettings) object;
        return isBlurEnabled == settings.isBlurEnabled
            && isLiquidGlassEnabled == settings.isLiquidGlassEnabled
            && blurIntensity == settings.blurIntensity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(isBlurEnabled, isLiquidGlassEnabled, blurIntensity);
    }
}
