package me.nipun.primevetclinic.listener;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;


public class ShakeDetector implements SensorEventListener {

    private static final float THRESHOLD = 8.0f; // sensitivity
    private static final long TIME_LIMIT = 1500; // max time to complete pattern

    private int step = 0;
    private long firstMoveTime = 0;

    private OnShakeListener listener;

    public interface OnShakeListener {
        void onShake();
    }

    public void setOnShakeListener(OnShakeListener listener) {
        this.listener = listener;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        float y = event.values[1]; // Y-axis (up/down)
        long now = System.currentTimeMillis();

        // Start timer on first movement
        if (step == 0) {
            if (Math.abs(y) > THRESHOLD) {
                firstMoveTime = now;
                step = (y > 0) ? 1 : 0; // must start with UP
            }
            return;
        }

        // Reset if too slow
        if (now - firstMoveTime > TIME_LIMIT) {
            step = 0;
            return;
        }

        switch (step) {

            case 1: // expect DOWN
                if (y < -THRESHOLD) step = 2;
                break;

            case 2: // expect UP
                if (y > THRESHOLD) step = 3;
                break;

            case 3: // expect DOWN
                if (y < -THRESHOLD) {
                    step = 0;

                    if (listener != null) {
                        listener.onShake(); // ✅ pattern complete
                    }
                }
                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}


