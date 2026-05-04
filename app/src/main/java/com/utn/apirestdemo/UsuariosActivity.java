package com.utn.apirestdemo;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class UsuariosActivity extends AppCompatActivity {

    // URL de la tabla USUARIOS en MockAPI
    private static final String API_URL = "https://69f28b23b15130b97352fee0.mockapi.io/users";
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON_TYPE = MediaType.parse("application/json");

    // ID del departamento seleccionado (viene del MainActivity)
    private String departamentoId;
    private String departamentoNombre;

    // Variables de la interfaz
    private TextView lblNombreDepto;
    private EditText txtId, txtNombre, txtEmail;
    private Button cmdCrear, cmdActualizar, cmdEliminar, cmdLimpiar, cmdVolver;
    private ListView listViewUsuarios;

    // Datos para la lista
    private ArrayList<String> listaNombres = new ArrayList<>();
    private ArrayList<JSONObject> listaUsuarios = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        // Recibir datos del departamento seleccionado
        departamentoId = getIntent().getStringExtra("departamentoId");
        departamentoNombre = getIntent().getStringExtra("departamentoNombre");

        // Vincular las variables con los IDs del XML
        lblNombreDepto = findViewById(R.id.lblNombreDepto);
        txtId = findViewById(R.id.txtIdUsuario);
        txtNombre = findViewById(R.id.txtNombreUsuario);
        txtEmail = findViewById(R.id.txtEmailUsuario);

        cmdCrear = findViewById(R.id.cmdCrearUsuario);
        cmdActualizar = findViewById(R.id.cmdActualizarUsuario);
        cmdEliminar = findViewById(R.id.cmdEliminarUsuario);
        cmdLimpiar = findViewById(R.id.cmdLimpiarUsuario);
        cmdVolver = findViewById(R.id.cmdVolver);

        listViewUsuarios = findViewById(R.id.listViewUsuarios);

        // Mostrar el nombre del departamento
        lblNombreDepto.setText("Departamento: " + departamentoNombre);

        // El campo ID es de solo lectura
        txtId.setEnabled(false);

        // Configurar el adaptador para la lista
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_activated_1, listaNombres);
        listViewUsuarios.setAdapter(adapter);

        // Al hacer clic en un usuario, cargar su detalle
        listViewUsuarios.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject usuario = listaUsuarios.get(position);
                txtId.setText(usuario.getString("id"));
                txtNombre.setText(usuario.getString("name"));
                txtEmail.setText(usuario.getString("email"));
            } catch (Exception e) {
                Toast.makeText(this, "Error al cargar detalle", Toast.LENGTH_SHORT).show();
            }
        });

        // Configurar botones
        configurarBotones();

        // Cargar usuarios de este departamento
        cargarUsuarios();
    }

    // ==================== Cargar usuarios filtrados por departamento ====================
    private void cargarUsuarios() {
        new Thread(() -> {
            try {
                // Obtener TODOS los usuarios de la API
                Request request = new Request.Builder().url(API_URL).build();
                Response response = client.newCall(request).execute();
                String body = response.body() != null ? response.body().string() : "[]";

                JSONArray array = new JSONArray(body);

                ArrayList<String> nombres = new ArrayList<>();
                ArrayList<JSONObject> usuarios = new ArrayList<>();

                // Filtrar solo los que pertenecen a este departamento
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String deptoId = obj.optString("departamentoId", "");

                    if (deptoId.equals(departamentoId)) {
                        usuarios.add(obj);
                        nombres.add(obj.getString("id") + " - " + obj.getString("name"));
                    }
                }

                runOnUiThread(() -> {
                    listaNombres.clear();
                    listaNombres.addAll(nombres);
                    listaUsuarios.clear();
                    listaUsuarios.addAll(usuarios);
                    adapter.notifyDataSetChanged();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Error al cargar usuarios: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    // ==================== Botones CRUD ====================
    private void configurarBotones() {

        // Evento CREAR usuario en este departamento
        cmdCrear.setOnClickListener(v -> {
            String nombre = txtNombre.getText().toString().trim();
            String email = txtEmail.getText().toString().trim();

            if (!validarDatos(nombre, email, null)) {
                return;
            }

            new Thread(() -> {
                try {
                    JSONObject json = new JSONObject();
                    json.put("name", nombre);
                    json.put("email", email);
                    json.put("departamentoId", departamentoId); // Vincula al departamento

                    Request request = new Request.Builder()
                            .url(API_URL)
                            .post(RequestBody.create(json.toString(), JSON_TYPE))
                            .build();

                    Response response = client.newCall(request).execute();
                    String body = response.body() != null ? response.body().string() : "{}";
                    JSONObject creado = new JSONObject(body);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Usuario creado con ID: " + creado.optString("id"), Toast.LENGTH_LONG).show();
                        limpiarCampos();
                        cargarUsuarios();
                    });

                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Error al crear: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }).start();
        });

        // Evento ACTUALIZAR
        cmdActualizar.setOnClickListener(v -> {
            String id = txtId.getText().toString().trim();
            String nombre = txtNombre.getText().toString().trim();
            String email = txtEmail.getText().toString().trim();

            if (id.isEmpty()) {
                Toast.makeText(this, "Seleccione un usuario de la lista", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!validarDatos(nombre, email, id)) {
                return;
            }

            new Thread(() -> {
                try {
                    JSONObject json = new JSONObject();
                    json.put("name", nombre);
                    json.put("email", email);
                    json.put("departamentoId", departamentoId);

                    Request request = new Request.Builder()
                            .url(API_URL + "/" + id)
                            .put(RequestBody.create(json.toString(), JSON_TYPE))
                            .build();

                    client.newCall(request).execute();

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Usuario " + id + " actualizado", Toast.LENGTH_LONG).show();
                        limpiarCampos();
                        cargarUsuarios();
                    });

                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }).start();
        });

        // Evento ELIMINAR
        cmdEliminar.setOnClickListener(v -> {
            String id = txtId.getText().toString().trim();

            if (id.isEmpty()) {
                Toast.makeText(this, "Seleccione un usuario para eliminar", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                try {
                    Request request = new Request.Builder()
                            .url(API_URL + "/" + id)
                            .delete()
                            .build();

                    client.newCall(request).execute();

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Usuario eliminado", Toast.LENGTH_LONG).show();
                        limpiarCampos();
                        cargarUsuarios();
                    });

                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }).start();
        });

        // Evento LIMPIAR
        cmdLimpiar.setOnClickListener(v -> limpiarCampos());

        // Evento VOLVER a la pantalla de departamentos
        cmdVolver.setOnClickListener(v -> finish());
    }

    // Método para limpiar los campos
    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtEmail.setText("");
    }

    // Método centralizado de validaciones
    private boolean validarDatos(String nombre, String email, String idActual) {
        // 1. Campos vacíos
        if (nombre.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return false;
        }

        // 2. Longitud mínima del nombre
        if (nombre.length() < 3) {
            Toast.makeText(this, "El nombre debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show();
            return false;
        }

        // 3. Formato de correo electrónico
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "El formato del correo no es válido", Toast.LENGTH_SHORT).show();
            return false;
        }

        // 4. Correo duplicado
        for (JSONObject usuario : listaUsuarios) {
            try {
                String emailGuardado = usuario.getString("email");
                String idGuardado = usuario.getString("id");

                if (emailGuardado.equalsIgnoreCase(email) && !idGuardado.equals(idActual)) {
                    Toast.makeText(this, "Ese correo ya está registrado por otro usuario", Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (Exception ignored) {}
        }

        return true;
    }
}
