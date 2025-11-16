package com.example.agendasqlite;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText nome;
    private EditText telefone;
    private Button salvar;
    private Database db;
    private List<Contato> listaContato;
    private ListView listView;
    private ArrayList<String> arrayCtt = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = Room.databaseBuilder(getApplicationContext(),Database.class, "contatos.db").build();

        nome = findViewById(R.id.editTextNome);
        telefone = findViewById(R.id.editTextPhone);
        salvar = findViewById(R.id.buttonSalvar);
        listView = findViewById(R.id.listViewCtt);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, arrayCtt);

        buscarBD();
        salvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarBD();
                buscarBD();
            }
        });
    }

    private void salvarBD() {
        String geted_nome = nome.getText().toString();
        String geted_tel = telefone.getText().toString();

        if (geted_nome.isEmpty() || geted_tel.isEmpty()){
            Toast.makeText(this, "Insira o nome e/ou telefone", Toast.LENGTH_LONG).show();
        }

        Contato novoContato = new Contato();
        novoContato.setNome(geted_nome);
        novoContato.setTelefone(geted_tel);
        new Thread(new Runnable() {
            @Override
            public void run() {
                db.contatoDAO().insertContato(novoContato);
            }
        }).start();
    }

    private void buscarBD(){
        new Thread(new Runnable() {
            @Override
            public void run() {
                listaContato = db.contatoDAO().selectAllContato();
                for (Contato contato : listaContato) {
                    arrayCtt.add(contato.getNome() + " - " + contato.getTelefone());
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        listView.setAdapter(adapter);
                    }
                });
            }
        }).start();
    }
}