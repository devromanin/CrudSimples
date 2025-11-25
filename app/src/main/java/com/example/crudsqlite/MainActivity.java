package com.example.crudsqlite;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.crudsqlite.adapter.UserAdapter;
import com.example.crudsqlite.database.DatabaseHelper;
import com.example.crudsqlite.model.User;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private UserAdapter adapter;
    private List<User> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = dbHelper.getAllUsers();
        adapter = new UserAdapter(userList, new UserAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(User user) {
                showUserDetails(user);
            }

            @Override
            public void onEditClick(User user) {
                showAddEditDialog(user);
            }

            @Override
            public void onDeleteClick(User user) {
                deleteUser(user);
            }
        });

        recyclerView.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> showAddEditDialog(null));

        loadUsers();
    }

    private void showAddEditDialog(final User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_user, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);

        if (user != null) {
            etName.setText(user.getName());
            etEmail.setText(user.getEmail());
            etPhone.setText(user.getPhone());
            builder.setTitle("Editar Usuário");
        } else {
            builder.setTitle("Adicionar Usuário");
        }

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            String phone = etPhone.getText().toString();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (user == null) {
                // Add new user
                User newUser = new User(name, email, phone);
                long id = dbHelper.addUser(newUser);
                if (id > 0) {
                    Toast.makeText(this, "Usuário adicionado", Toast.LENGTH_SHORT).show();
                    loadUsers();
                }
            } else {
                // Update user
                user.setName(name);
                user.setEmail(email);
                user.setPhone(phone);
                int count = dbHelper.updateUser(user);
                if (count > 0) {
                    Toast.makeText(this, "Usuário atualizado", Toast.LENGTH_SHORT).show();
                    loadUsers();
                }
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.create().show();
    }

    private void deleteUser(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir Usuário")
                .setMessage("Tem certeza que deseja excluir " + user.getName() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    dbHelper.deleteUser(user.getId());
                    Toast.makeText(this, "Usuário excluído", Toast.LENGTH_SHORT).show();
                    loadUsers();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showUserDetails(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Detalhes do Usuário")
                .setMessage("Nome: " + user.getName() +
                        "\nEmail: " + user.getEmail() +
                        "\nTelefone: " + user.getPhone())
                .setPositiveButton("OK", null)
                .show();
    }

    private void loadUsers() {
        userList.clear();
        userList.addAll(dbHelper.getAllUsers());
        adapter.updateUsers(userList);
    }
}