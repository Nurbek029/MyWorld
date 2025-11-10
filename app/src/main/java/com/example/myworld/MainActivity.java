package com.example.myworld;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MyDrawingView myDrawingView = new MyDrawingView(this);
        setContentView(myDrawingView);
    }
}