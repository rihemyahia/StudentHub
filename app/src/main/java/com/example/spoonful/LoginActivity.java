package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private Button btnLogin;
    private EditText etEmail, etPassword;
    UserPersistant userPersistant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        userPersistant= new UserPersistant(this);
        btnLogin   = findViewById(R.id.btnLogin);
        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin.setOnClickListener(v -> {
            String password = etPassword.getText().toString();
            String email    = etEmail.getText().toString();

            if (password.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
User user=userPersistant.findByEmail(email);
            if(user==null){
                Toast.makeText(this,R.string.msg_email_inconnu,Toast.LENGTH_SHORT).show();
                return;
            }
if(!user.getPassword().equals(password)){
    Toast.makeText(this,R.string.msg_connexion_ko,Toast.LENGTH_SHORT).show();
    return;

}

            Toast.makeText(this, R.string.msg_connexion_ok, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("prenom", user.getPrenom());
            intent.putExtra("user_id", user.getId());

            intent.putExtra("email",  user.getEmail());
            startActivity(intent);
            finish();


        });

        TextView tvGoRegister = findViewById(R.id.tvGoRegister);
        tvGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();});
    }
}