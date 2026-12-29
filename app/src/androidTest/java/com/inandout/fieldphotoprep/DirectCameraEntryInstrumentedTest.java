package com.inandout.fieldphotoprep;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.Bundle;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class DirectCameraEntryInstrumentedTest {
    @Test
    public void directCameraEntryIsOptInAndDoesNotRepeatOnRecreation() {
        Intent direct = new Intent().putExtra(PhotoCaptureActivity.EXTRA_OPEN_CAMERA, true);
        assertTrue(PhotoCaptureActivity.shouldOpenCameraOnEntry(direct, null));
        assertFalse(PhotoCaptureActivity.shouldOpenCameraOnEntry(direct, new Bundle()));
        assertFalse(PhotoCaptureActivity.shouldOpenCameraOnEntry(new Intent(), null));
        assertFalse(PhotoCaptureActivity.shouldOpenCameraOnEntry(
                new Intent().putExtra(PhotoCaptureActivity.EXTRA_OPEN_CAMERA, false), null));
    }
}
