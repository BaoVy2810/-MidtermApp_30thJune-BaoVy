package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    protected void setupBackButton(int titleResId) {
        TextView btnBack = findViewById(R.id.btnBack);
        TextView txtTitle = findViewById(R.id.txtToolbarTitle);

        if (btnBack == null) {
            View toolbarRoot = findViewById(R.id.toolbarRoot);
            if (toolbarRoot != null) {
                btnBack = toolbarRoot.findViewById(R.id.btnBack);
                txtTitle = toolbarRoot.findViewById(R.id.txtToolbarTitle);
            }
        }

        if (txtTitle != null) {
            txtTitle.setText(titleResId);
        }
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }
}
