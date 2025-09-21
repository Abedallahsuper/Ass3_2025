package com.example.ass3_2025;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
//Marked by Mahmoud
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button start, stop;
    TextView statusText, currentTime, totalTime;
    SeekBar progressBar;
    Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        start = findViewById(R.id.play);
        stop = findViewById(R.id.stop);
        statusText = findViewById(R.id.textView);
        progressBar = findViewById(R.id.progressBar);
        currentTime = findViewById(R.id.currentTime);
        totalTime = findViewById(R.id.totalTime);

        start.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, MyService.class);
            startService(i);
            statusText.setText("Playing");
        });

        stop.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, MyService.class);
            stopService(i);
            statusText.setText("Stopped");
        });

        progressBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            boolean userTouch = false;

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && MyService.getMediaPlayer() != null) {
                    MyService.getMediaPlayer().seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { userTouch = true; }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { userTouch = false; }
        });

        new Thread(() -> {
            while (true) {
                try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }
                runOnUiThread(() -> {
                    if (MyService.getMediaPlayer() != null) {
                        try {
                            int duration = MyService.getMediaPlayer().getDuration();
                            int current = MyService.getMediaPlayer().getCurrentPosition();
                            progressBar.setMax(duration);
                            progressBar.setProgress(current);

                            currentTime.setText(formatTime(current));
                            totalTime.setText(formatTime(duration));
                        } catch (IllegalStateException e) { }
                    }
                });
            }
        }).start();
    }

    private String formatTime(int millis) {
        int minutes = (millis / 1000) / 60;
        int seconds = (millis / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
