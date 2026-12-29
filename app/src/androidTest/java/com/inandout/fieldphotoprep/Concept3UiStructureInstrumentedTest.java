package com.inandout.fieldphotoprep;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class Concept3UiStructureInstrumentedTest {
    @Test
    public void threeScreensShareCompactIconNavigationAndFieldActions() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        for (int layout : new int[]{R.layout.screen_home_properties,
                R.layout.screen_work_orders, R.layout.screen_photos}) {
            View screen = inflater.inflate(layout, null, false);
            View nav = screen.findViewById(R.id.field_bottom_navigation);
            assertNotNull(nav);
            assertEquals(dp(context, 56), nav.getLayoutParams().height);
            for (int id : new int[]{R.id.nav_home, R.id.nav_work_orders, R.id.nav_photos}) {
                Button item = screen.findViewById(id);
                assertNotNull(item.getCompoundDrawables()[1]);
                assertEquals(1, item.getMaxLines());
                assertEquals(11 * context.getResources().getDisplayMetrics().scaledDensity,
                        item.getTextSize(), 1.0f); // Android rounds resource dimensions to pixels.
            }
        }
        View home = inflater.inflate(R.layout.screen_home_properties, null, false);
        assertNotNull(home.findViewById(R.id.home_property_list));
        assertNotNull(home.findViewById(R.id.home_new_address_button));
        // The company strip may grow with larger accessibility text, never shrink below a tap target.
        View companyStrip = home.findViewById(R.id.drive_status_strip);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, companyStrip.getLayoutParams().height);
        assertTrue(((android.widget.LinearLayout) companyStrip).getMinimumHeight() >= dp(context, 48));
        assertNotNull(home.findViewById(R.id.home_company_click_target));
        assertNotNull(home.findViewById(R.id.home_refresh_button));
        assertEquals(dp(context, 48), home.findViewById(R.id.home_refresh_button).getLayoutParams().height);
        assertNotNull(home.findViewById(R.id.home_connect_button));

        // The property count sits below the title, not squeezed between it and New Address.
        TextView propertyCount = home.findViewById(R.id.home_property_count);
        assertEquals(1, propertyCount.getMaxLines());
        assertEquals(android.widget.LinearLayout.VERTICAL,
                ((android.widget.LinearLayout) propertyCount.getParent()).getOrientation());
        assertNotNull(home.findViewById(R.id.home_property_search));

        View work = inflater.inflate(R.layout.screen_work_orders, null, false);
        assertNotNull(work.findViewById(R.id.work_order_list));
        Button workDate = work.findViewById(R.id.work_order_date_button);
        Button workCreate = work.findViewById(R.id.work_order_create_button);
        assertNotNull(workDate);
        assertNotNull(workCreate);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, workDate.getLayoutParams().width);
        assertEquals(dp(context, 48), workDate.getLayoutParams().height);
        float dateTextSp = workDate.getTextSize()
                / context.getResources().getDisplayMetrics().scaledDensity;
        assertEquals(14f, dateTextSp, 0.6f); // Android rounds sp resources to device pixels.
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, workCreate.getLayoutParams().width);
        assertNotNull(work.findViewById(R.id.work_order_photos));
        // The correction action must extend the Work Orders screen, not displace its
        // established refresh, selection, photos, reuse, create or navigation controls.
        assertNotNull(work.findViewById(R.id.work_order_back));
        assertNotNull(work.findViewById(R.id.work_order_refresh));
        assertNotNull(work.findViewById(R.id.work_order_list));
        assertNotNull(work.findViewById(R.id.work_order_photos));
        Button workEdit = work.findViewById(R.id.work_order_edit);
        assertNotNull(workEdit);
        assertEquals("Edit Work Order", workEdit.getText().toString());
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, workEdit.getLayoutParams().width);
        assertEquals(dp(context, 48), workEdit.getLayoutParams().height);
        Button clearReuse = work.findViewById(R.id.work_order_clear_reuse);
        assertNotNull(clearReuse);
        assertEquals("Clear & Reuse", clearReuse.getText().toString());
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, clearReuse.getLayoutParams().width);
        assertEquals(dp(context, 48), clearReuse.getLayoutParams().height);
        assertEquals("Add Work Order", workCreate.getText().toString());

        View photos = inflater.inflate(R.layout.screen_photos, null, false);
        assertNotNull(photos.findViewById(R.id.photos_open_camera));
        assertNotNull(photos.findViewById(R.id.photos_pending_list));
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT,
                photos.findViewById(R.id.photos_discard_selected).getLayoutParams().width);
        assertEquals(dp(context, 48),
                photos.findViewById(R.id.photos_discard_selected).getLayoutParams().height);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT,
                photos.findViewById(R.id.photos_upload_selected).getLayoutParams().width);
        View row = inflater.inflate(R.layout.row_photo, null, false);
        View photoCheck = row.findViewById(R.id.photo_row_check);
        assertNotNull(photoCheck);
        assertEquals(dp(context, 48), photoCheck.getLayoutParams().width);
        assertEquals(dp(context, 48), photoCheck.getLayoutParams().height);
        assertNotNull(row.findViewById(R.id.photo_row_thumb));
    }

    @Test
    public void directCameraEntryIsOptInAndDoesNotRepeatOnRecreation() {
        Intent direct = new Intent().putExtra(PhotoCaptureActivity.EXTRA_OPEN_CAMERA, true);
        assertTrue(PhotoCaptureActivity.shouldOpenCameraOnEntry(direct, null));
        assertFalse(PhotoCaptureActivity.shouldOpenCameraOnEntry(direct, new Bundle()));
        assertFalse(PhotoCaptureActivity.shouldOpenCameraOnEntry(new Intent(), null));
        assertFalse(PhotoCaptureActivity.shouldOpenCameraOnEntry(
                new Intent().putExtra(PhotoCaptureActivity.EXTRA_OPEN_CAMERA, false), null));
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
