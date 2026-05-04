package com.utn.apirestdemo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class DepartamentosActivity extends AppCompatActivity {

    // Variables de la interfaz
    private EditText txtId, txtNombre, txtDescripcion;
    private Button cmdCrear, cmdActualizar, cmdEliminar, cmdLimpiar, cmdVerUsuarios;
    private ListView listViewDepartamentos;

    // Datos para la lista (maestro)
    private ArrayList<String> listaNombres = new ArrayList<>();
    private ArrayList<JSONObject> listaDepartamentos = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_departamentos);

        // Vincular las variables con los IDs del XML
        txtId = findViewById(R.id.txtIdDepto);
        txtNombre = findViewById(R.id.txtNombreDepto);
        txtDescripcion = findViewById(R.id.txtDescripcionDepto);

        cmdCrear = findViewById(R.id.cmdCrearDepto);
        cmdActualizar = findViewById(R.id.cmdActualizarDepto);
        cmdEliminar = findViewById(R.id.cmdEliminarDepto);
        cmdLimpiar = findViewById(R.id.cmdLimpiarDepto);
        cmdVerUsuarios = findViewById(R.id.cmdVerUsuarios);

        listViewDepartamentos = findViewById(R.id.listViewDepartamentos);

        // El campo ID es de solo lectura
        txtId.setEnabled(false);

        // Configurar el adaptador para la lista maestra
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_activated_1, listaNombres);
        listViewDepartamentos.setAdapter(adapter);

        // Al hacer clic en un elemento de la lista, se carga el detalle
        listViewDepartamentos.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject depto = listaDepartamentos.get(position);
                txtId.setText(depto.getString("id"));
                txtNombre.setText(depto.getString("nombre"));
                txtDescripcion.setText(depto.getString("descripcion"));
            } catch (Exception e) {
                Toast.makeText(this, "Error al cargar detalle", Toast.LENGTH_SHORT).show();
            }
        });

        // Configurar los eventos de los botones
        configurarBotones();

        // Cargar la lista de departamentos al iniciar
        cargarDepartamentos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDepartamentos();
    }

    // ==================== MAESTRO: Cargar lista de departamentos ====================
    private void cargarDepartamentos() {
        new Thread(() -> {
            try {
                String body = ApiClient.getDepartamentos();
                JSONArray array = new JSONArray(body);

                ArrayList<String> nombres = new ArrayList<>();
                ArrayList<JSONObject> deptos = new ArrayList<>();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    deptos.add(obj);
                    nombres.add(obj.getString("id") + " - " + obj.getString("nombre"));
                }

                runOnUiThread(() -> {
                    listaNombres.clear();
                    listaNombres.addAll(nombres);
                    listaDepartamentos.clear();
                    listaDepartamentos.addAll(deptos);
                    adapter.notifyDataSetChanged();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Error al cargar departamentos: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    // ==================== DETALLE: Botones CRUD ====================
    private void configurarBotones() {

        // Evento CREAR
        cmdCrear.setOnClickListener(v -> {
            String nombre = txtNombre.getText().toString().trim();
            String descripcion = txtDescripcion.getText().toString().trim();

            if (nombre.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(this, "Nombre y Descripción son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validar nombre duplicado
            for (JSONObject depto : listaDepartamentos) {
                try {
                    if (depto.getString("nombre").equalsIgnoreCase(nombre)) {
                        Toast.makeText(this, "Ya existe un departamento con ese nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (Exception ignored) {}
            }

            new Thread(() -> {
                try {
                    JSONObject json = new JSONObject();
                    json.put("nombre", nombre);
                    json.put("descripcion", descripcion);

                    String respuesta = ApiClient.crearDepartamento(json.toString());
                    JSONObject creado = new JSONObject(respuesta);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Departamento creado con ID: " + creado.optString("id"), Toast.LENGTH_LONG).show();
                        limpiarCampos();
                        cargarDepartamentos();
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
            String descripcion = txtDescripcion.getText().toString().trim();

            if (id.isEmpty()) {
                Toast.makeText(this, "Seleccione un departamento de la lista", Toast.LENGTH_SHORT).show();
                return;
            }
            if (nombre.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validar nombre duplicado (excluyendo el actual)
            for (JSONObject depto : listaDepartamentos) {
                try {
                    if (depto.getString("nombre").equalsIgnoreCase(nombre) && !depto.getString("id").equals(id)) {
                        Toast.makeText(this, "Ya existe otro departamento con ese nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (Exception ignored) {}
            }

            new Thread(() -> {
                try {
                    JSONObject json = new JSONObject();
                    json.put("nombre", nombre);
                    json.put("descripcion", descripcion);

                    ApiClient.actualizarDepartamento(id, json.toString());

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Departamento " + id + " actualizado", Toast.LENGTH_LONG).show();
                        limpiarCampos();
                        cargarDepartamentos();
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
                Toast.makeText(this, "Seleccione un departamento para eliminar", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                try {
                    ApiClient.eliminarDepartamento(id);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Departamento eliminado", Toast.LENGTH_LONG).show();
                        limpiarCampos();
                        cargarDepartamentos();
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

        // Evento VER USUARIOS del departamento seleccionado
        cmdVerUsuarios.setOnClickListener(v -> {
            String id = txtId.getText().toString().trim();
            String nombre = txtNombre.getText().toString().trim();

            if (id.isEmpty()) {
                Toast.makeText(this, "Seleccione un departamento primero", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("departamentoId", id);
            intent.putExtra("departamentoNombre", nombre);
            startActivity(intent);
        });
    }

    // Método para limpiar los campos del detalle
    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        
        // Remover el resaltado de la lista forzando el reinicio del adaptador
        listViewDepartamentos.clearChoices();
        listViewDepartamentos.setAdapter(adapter);
    }
}
