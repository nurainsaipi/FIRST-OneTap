package com.kuatkuat.first.ui.tracking;

import android.os.Bundle;
import androidx.annotation.Nullable;
import com.kuatkuat.first.R;
import com.kuatkuat.first.ui.base.BaseActivity;

public class AiAnalysisActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_analysis);

        findViewById(R.id.btnAiBack).setOnClickListener(v -> finish());
    }
}
