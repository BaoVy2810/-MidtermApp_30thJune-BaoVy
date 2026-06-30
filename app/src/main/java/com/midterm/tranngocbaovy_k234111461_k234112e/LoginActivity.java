package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {
    EditText edtUserName, edtPassword;
    TextView txtMessage;
    ImageView imgSaveLoginCheck;
    RadioButton radAdmin, radCustomer;
    Button btnLogin, btnExit;
    ImageView imgTogglePassword;

    String name_share_pref = "LoginInfo";
    private static final String PREF_ROLE_ADMIN = "admin";
    private boolean passwordVisible = false;
    private boolean saveLoginChecked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        addViews();
        loadLoginFields();
        setupSaveLoginRow();

        DatabaseHelper.getInstance(this).getWritableDatabase();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addViews() {
        edtUserName = findViewById(R.id.edtUserName);
        edtPassword = findViewById(R.id.edtPassword);
        txtMessage = findViewById(R.id.txtMessage);
        imgSaveLoginCheck = findViewById(R.id.imgSaveLoginCheck);
        radAdmin = findViewById(R.id.radAdmin);
        radCustomer = findViewById(R.id.radCustomer);
        btnLogin = findViewById(R.id.btnLogin);
        btnExit = findViewById(R.id.btnExit);
        imgTogglePassword = findViewById(R.id.imgTogglePassword);

        imgTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
    }

    private void updateSaveLoginIcon() {
        imgSaveLoginCheck.setImageResource(
                saveLoginChecked ? R.drawable.ic_checkbox_checked : R.drawable.ic_checkbox_unchecked);
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            imgTogglePassword.setImageResource(R.drawable.eye);
        } else {
            edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            imgTogglePassword.setImageResource(R.drawable.hidden);
        }
        edtPassword.setSelection(edtPassword.getText().length());
    }

    private void loadLoginFields() {
        SharedPreferences preferences = getSharedPreferences(name_share_pref, MODE_PRIVATE);
        boolean saved = preferences.getBoolean("Saved", false);
        if (saved) {
            String username = preferences.getString("Username", "");
            if ("employee".equals(username)) {
                username = "customer";
            }
            edtUserName.setText(username);
            edtPassword.setText(preferences.getString("Password", ""));
            boolean savedAsAdmin = PREF_ROLE_ADMIN.equals(preferences.getString("Role", ""));
            radAdmin.setChecked(savedAsAdmin);
            radCustomer.setChecked(!savedAsAdmin);
        }
        saveLoginChecked = saved;
        updateSaveLoginIcon();
    }

    private void setupSaveLoginRow() {
        View layoutSaveLogin = findViewById(R.id.layoutSaveLogin);
        layoutSaveLogin.setOnClickListener(v -> {
            saveLoginChecked = !saveLoginChecked;
            updateSaveLoginIcon();
        });
    }

    public void loginSystem(View view) {
        String username = edtUserName.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        boolean loginAsAdmin = radAdmin.isChecked();

        txtMessage.setVisibility(View.GONE);

        if (username.isEmpty() || password.isEmpty()) {
            txtMessage.setVisibility(View.VISIBLE);
            txtMessage.setText(R.string.msg_empty_fields);
            return;
        }

        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        int userId = dbHelper.login(username, password);

        if (userId == -1) {
            txtMessage.setVisibility(View.VISIBLE);
            txtMessage.setText(R.string.msg_login_failed);
            return;
        }

        String dbRole = dbHelper.getUserRole(userId);
        boolean isDbAdmin = "admin".equalsIgnoreCase(dbRole);

        if (loginAsAdmin != isDbAdmin) {
            txtMessage.setVisibility(View.VISIBLE);
            txtMessage.setText(R.string.msg_role_mismatch);
            return;
        }

        SharedPreferences preferences = getSharedPreferences(name_share_pref, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        if (saveLoginChecked) {
            editor.putString("Username", username);
            editor.putString("Password", password);
            editor.putString("Role", loginAsAdmin ? PREF_ROLE_ADMIN : "customer");
            editor.putBoolean("Saved", true);
        } else {
            editor.clear();
        }
        editor.apply();

        Toast.makeText(this, R.string.msg_login_success, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("USERNAME", username);
        intent.putExtra("ROLE", dbRole);
        startActivity(intent);
    }

    public void exitSystem(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.str_exit);
        builder.setMessage(R.string.msg_exit_confirm);
        builder.setPositiveButton(R.string.str_yes, (dialog, i) -> finish());
        builder.setNegativeButton(R.string.str_no, (dialog, i) -> dialog.dismiss());
        builder.create().show();
    }

    BroadcastReceiver internetReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm.getActiveNetworkInfo();
            boolean isConnected = (ni != null && ni.isConnected());
            btnLogin.setEnabled(isConnected);
            if (!isConnected) {
                Toast.makeText(context, R.string.msg_no_internet, Toast.LENGTH_LONG).show();
            }
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(internetReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(internetReceiver);
    }
}
