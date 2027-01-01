package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LiteMode;import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.SeekBarView;
import org.telegram.utils.glass.GlassEngine;

/**
 * Dedicated settings page for this fork's Liquid Glass restyle, like GlassGram's own page.
 * Everything here writes to the same preferences the rest of the app already reads, so the
 * tab bar, chat bubbles and message text react without any new storage.
 */
public class LiquidGlassSettingsActivity extends BaseFragment {

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("Liquid Glass");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        if (parentLayout != null && parentLayout.isRightLayout()) {
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_close);
        }

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        final LiquidGlassPreviewView preview = new LiquidGlassPreviewView(context); preview.setBlur(MainTabsActivity.getTabBarBlurIntensity()); preview.setSearchShown(MainTabsActivity.isTabBarSearchCircleShown()); preview.setBubbleRadius(SharedConfig.bubbleRadius); preview.setFontSize(SharedConfig.fontSize); content.addView(preview, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(190))); content.addView(header(context, "Liquid Glass"));
        content.addView(new SliderCell(context, "Liquid Glass Blur", "%", 0, 100,
                MainTabsActivity::getTabBarBlurIntensity,
                (value, stop) -> {
                    MessagesController.getGlobalMainSettings().edit()
                            .putInt(MainTabsActivity.PREF_TAB_BAR_BLUR_INTENSITY, value).apply();
                    preview.setBlur(value); GlassEngine.getCurrentGlassSettings(); if (getParentActivity() != null) { getParentActivity().getWindow().getDecorView().invalidate(); } // GlassGram update(): redraw glass live while sliding
                }));
        content.addView(header(context, "Tab Bar")); TextCell searchToggle = new TextCell(context, 20, false, true, null); // needCheck=true: Switch dibuat, sebelumnya null -> crash setChecked searchToggle.heightDp = 56;
        searchToggle.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        searchToggle.setTextAndCheck("Search Button (bottom-right circle)", MainTabsActivity.isTabBarSearchCircleShown(), false);
        searchToggle.setOnClickListener(v -> {
            boolean shown = !MainTabsActivity.isTabBarSearchCircleShown();
            MessagesController.getGlobalMainSettings().edit()
                    .putBoolean(MainTabsActivity.PREF_TAB_BAR_SEARCH_CIRCLE, shown).apply();
            searchToggle.setChecked(shown); preview.setSearchShown(shown);
        });
        content.addView(searchToggle, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56))); TextCell glassToggle = new TextCell(context, 20, false, true, null); glassToggle.heightDp = 56; glassToggle.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite)); glassToggle.setTextAndCheck("Liquid Glass", LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS), false); glassToggle.setOnClickListener(v -> { boolean on = !LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS); LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, on); if (on) { LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, true); } glassToggle.setChecked(on); GlassEngine.getCurrentGlassSettings(); if (getParentActivity() != null) { getParentActivity().getWindow().getDecorView().invalidate(); } }); content.addView(glassToggle, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));
        content.addView(info(context, "One blur for every glass surface: bottom tab capsule, header droplets, search, chat input and glass menus. 50% is the stock radius. Turn the search circle off to widen the capsule."));

        content.addView(header(context, "Chat"));
        content.addView(new SliderCell(context, "Bubble Radius", " dp", 0, 24,
                () -> SharedConfig.bubbleRadius,
                (value, stop) -> {
                    SharedConfig.bubbleRadius = value; preview.setBubbleRadius(value);
                    mainSettings().edit().putInt("bubbleRadius", value).apply();
                }));
        content.addView(new SliderCell(context, "Message Text Size", "", 12, 30,
                () -> SharedConfig.fontSize,
                (value, stop) -> {
                    SharedConfig.fontSize = value; preview.setFontSize(value);
                    SharedConfig.fontSizeIsDefault = false;
                    mainSettings().edit().putInt("fons_size", value).apply();
                    if (stop) {
                        Theme.createChatResources(context, false);
                    }
                }));
        content.addView(info(context, "Corner radius of message bubbles and the size of message text. Wider ranges than iOS offers."));

        ScrollView scrollView = new ScrollView(context);
        scrollView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        fragmentView = scrollView;
        return fragmentView;
    }

    private static SharedPreferences mainSettings() {
        return ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Activity.MODE_PRIVATE);
    }

    private static TextView header(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        view.setTypeface(AndroidUtilities.bold());
        view.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        view.setPadding(dp(21), dp(18), dp(21), dp(8));
        return view;
    }

    private static TextView info(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        view.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        view.setPadding(dp(21), dp(8), dp(21), dp(4));
        return view;
    }

    private interface ValueGetter {
        int get();
    }

    private interface ValueSetter {
        void set(int value, boolean stop);
    }

    private static class SliderCell extends FrameLayout {
        private final TextView label;
        private final SeekBarView seek;
        private final String title;
        private final String suffix;
        private final int min;
        private final int max;
        private final ValueGetter getter;

        SliderCell(Context context, String title, String suffix, int min, int max, ValueGetter getter, ValueSetter setter) {
            super(context);
            this.title = title;
            this.suffix = suffix;
            this.min = min;
            this.max = max;
            this.getter = getter;
            setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            label = new TextView(context);
            label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            label.setTypeface(AndroidUtilities.bold());
            label.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
            addView(label, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                    Gravity.TOP | Gravity.FILL_HORIZONTAL, 21, 17, 21, 0));
            seek = new SeekBarView(context, true, null);
            seek.setReportChanges(true);
            seek.setDelegate(new SeekBarView.SeekBarViewDelegate() {
                @Override
                public void onSeekBarDrag(boolean stop, float progress) {
                    int value = min + Math.round(progress * (max - min));
                    setter.set(value, stop);
                    label.setText(title + ": " + value + suffix);
                }

                @Override
                public void onSeekBarPressed(boolean pressed) {
                }

                @Override
                public CharSequence getContentDescription() {
                    return label.getText();
                }
            });
            addView(seek, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 44, Gravity.TOP, 6, 44, 6, 0));
            update();
        }

        void update() {
            int value = Math.max(min, Math.min(max, getter.get()));
            label.setText(title + ": " + value + suffix);
            seek.setProgress((value - min) / (float) (max - min));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(dp(96), MeasureSpec.EXACTLY));
        }
    }
}
