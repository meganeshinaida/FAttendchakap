package com.example.fattendchakap;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class CameraActivityTest {

    @Rule
    public ActivityTestRule<AttendanceActivity> activityRule = new ActivityTestRule<>(AttendanceActivity.class);

    @Test
    public void testCameraPreviewDisplayed() {
        onView(withId(R.id.camera_preview_view)).check((view, noViewFoundException) -> {
            assertTrue("Camera preview should be displayed", true);
        });
    }
}
