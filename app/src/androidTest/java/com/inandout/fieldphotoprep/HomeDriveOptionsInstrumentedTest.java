package com.inandout.fieldphotoprep;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Method;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public final class HomeDriveOptionsInstrumentedTest {
    @Test
    public void homeOverflowKeepsAccountReachableWhenDriveIsUnsafeAndHonorsBusyState() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences raw =
                context.getSharedPreferences("field_photo_prep", Context.MODE_PRIVATE);
        raw.edit()
                .clear()
                .putString("workspace_tree_uri", "content://com.example.documents/tree/photos")
                .putString("workspace_folder_id", "workspace")
                .putString("workspace_folder_name", "Photos")
                .putString("current_company_folder_id", "company")
                .putString("current_company_folder_name", "HNP Jobs")
                .commit();

        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(intent)) {
            FirstRunAuthTestHelper.dismissRequiredGateIfPresent();
            scenario.onActivity(activity -> {
                Button overflow = activity.findViewById(R.id.home_drive_options_button);
                assertEquals("Menu", overflow.getText().toString());
                assertNotNull("Menu must have a visible start icon", overflow.getCompoundDrawablesRelative()[0]);
                assertEquals(Math.round(48 * activity.getResources().getDisplayMetrics().density),
                        overflow.getLayoutParams().height);
                overflow.setVisibility(View.VISIBLE);
                overflow.setEnabled(true);
                assertTrue(overflow.performClick());
            });

            assertTrue("Unsafe binding must not expose Switch Company",
                    findText(instrumentation, "Switch Company").isEmpty());
            assertTrue("Unsafe binding must not expose Add Company",
                    findText(instrumentation, "Add Company").isEmpty());
            assertTrue("Unsafe binding must not expose Edit Company",
                    findText(instrumentation, "Edit Company").isEmpty());
            assertTrue("Unsafe binding must not expose Change Workspace",
                    findText(instrumentation, "Change Workspace").isEmpty());
            assertFalse("Home overflow must keep App Status reachable while Drive is blocked",
                    awaitText(instrumentation, "App Status").isEmpty());
            assertFalse("Home overflow must keep Account reachable while Drive is blocked",
                    awaitText(instrumentation, "Account").isEmpty());
            assertTrue("Blocked Drive options must not invent a Settings surface",
                    findText(instrumentation, "Settings").isEmpty());

            List<AccessibilityNodeInfo> cancelNodes = awaitText(instrumentation, "Cancel");
            assertFalse("Drive options must remain dismissible", cancelNodes.isEmpty());
            AccessibilityNodeInfo cancel = clickableAncestor(cancelNodes.get(0));
            assertNotNull(cancel);
            assertTrue(cancel.performAction(AccessibilityNodeInfo.ACTION_CLICK));
            instrumentation.waitForIdleSync();

            scenario.onActivity(activity -> {
                try {
                    Method renderSelector = MainActivity.class.getDeclaredMethod(
                            "renderCompanySwitchControl", boolean.class, DriveFolder.class);
                    renderSelector.setAccessible(true);
                    renderSelector.invoke(
                            activity,
                            true,
                            new DriveFolder("company", "HNP Jobs"));

                    View companyTarget = activity.findViewById(R.id.home_company_click_target);
                    View chevron = activity.findViewById(R.id.home_company_chevron);

                    assertTrue("Company selector chevron must be visible in multi-company mode",
                            chevron.getVisibility() == View.VISIBLE);
                    assertTrue("Company-name area must open the company chooser directly",
                            companyTarget.hasOnClickListeners());
                    assertTrue("Company selector must be enabled while idle",
                            companyTarget.isEnabled());
                    assertTrue("Company selector must be clickable while idle",
                            companyTarget.isClickable());
                } catch (Exception error) {
                    throw new AssertionError(error);
                }
            });

            scenario.onActivity(activity -> {
                try {
                    Method setBusy = MainActivity.class.getDeclaredMethod("setBusy", String.class);
                    setBusy.setAccessible(true);
                    View overflow = activity.findViewById(R.id.home_drive_options_button);
                    View companyTarget = activity.findViewById(R.id.home_company_click_target);
                    View chevron = activity.findViewById(R.id.home_company_chevron);
                    overflow.setVisibility(View.VISIBLE);
                    overflow.setEnabled(true);
                    companyTarget.setEnabled(true);
                    companyTarget.setClickable(true);
                    setBusy.invoke(activity, "Test Drive operation");
                    assertFalse("Drive options must be disabled while Drive work is busy",
                            overflow.isEnabled());
                    assertFalse("Company selector must be disabled while Drive work is busy",
                            companyTarget.isEnabled());
                    assertFalse("Company selector must not remain clickable while Drive work is busy",
                            companyTarget.isClickable());
                    assertTrue("Busy state may leave the selector affordance visible",
                            chevron.getVisibility() == View.VISIBLE);
                } catch (Exception error) {
                    throw new AssertionError(error);
                }
            });
        } finally {
            raw.edit().clear().commit();
        }
    }

    @Test
    public void legacySingleCompanyModeHidesCompanySelectorChevron() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences raw =
                context.getSharedPreferences("field_photo_prep", Context.MODE_PRIVATE);
        raw.edit()
                .clear()
                .putString("master_tree_uri", "content://com.example.documents/tree/hnp")
                .putString("master_folder_id", "hnp")
                .putString("master_folder_name", "HNP Jobs")
                .commit();

        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(intent)) {
            FirstRunAuthTestHelper.dismissRequiredGateIfPresent();
            scenario.onActivity(activity -> {
                try {
                    Method renderSelector = MainActivity.class.getDeclaredMethod(
                            "renderCompanySwitchControl", boolean.class, DriveFolder.class);
                    renderSelector.setAccessible(true);
                    renderSelector.invoke(
                            activity,
                            true,
                            new DriveFolder("hnp", "HNP Jobs"));

                    View companyTarget = activity.findViewById(R.id.home_company_click_target);
                    View chevron = activity.findViewById(R.id.home_company_chevron);
                    assertTrue("Legacy single-company mode must hide the multi-company chevron",
                            chevron.getVisibility() == View.GONE);
                    assertFalse("Legacy single-company header must not act as a company chooser",
                            companyTarget.isClickable());
                } catch (Exception error) {
                    throw new AssertionError(error);
                }
            });
        } finally {
            raw.edit().clear().commit();
        }
    }

    private static List<AccessibilityNodeInfo> awaitText(
            Instrumentation instrumentation,
            String text) throws InterruptedException {
        for (int attempt = 0; attempt < 150; attempt++) {
            instrumentation.waitForIdleSync();
            List<AccessibilityNodeInfo> nodes = findText(instrumentation, text);
            if (!nodes.isEmpty()) {
                return nodes;
            }
            Thread.sleep(100);
        }
        return findText(instrumentation, text);
    }

    private static List<AccessibilityNodeInfo> findText(
            Instrumentation instrumentation,
            String text) {
        try {
            AccessibilityNodeInfo root =
                    instrumentation.getUiAutomation().getRootInActiveWindow();
            if (root == null) {
                return List.of();
            }
            return root.findAccessibilityNodeInfosByText(text);
        } catch (RuntimeException ignored) {
            // Treat a transient UiAutomation reconnect as "not visible yet"; awaitText retries.
            return List.of();
        }
    }

    private static AccessibilityNodeInfo clickableAncestor(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo current = node;
        while (current != null && !current.isClickable()) {
            current = current.getParent();
        }
        return current;
    }
}
