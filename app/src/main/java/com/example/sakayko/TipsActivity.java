    package com.example.sakayko;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sakayko.databinding.ActivityTipsBinding;

public class TipsActivity extends AppCompatActivity {

    private ActivityTipsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityTipsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
    }
}
