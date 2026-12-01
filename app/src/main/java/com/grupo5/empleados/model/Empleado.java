package com.grupo5.empleados.model;

import java.util.HashMap;
import java.util.Map;

public class Empleado {

    private String id;
    private String uid;
    private String nombre;
    private String apellido;
    private String puesto;
    private String departamento;
    private String correo;
    private String telefono;
    private double salario;
    private String fechaIngreso;

    public Empleado() {
    }

    public Empleado(String id, String nombre, String apellido, String puesto, String departamento,
                    String correo, String telefono, double salario, String fechaIngreso) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.puesto = puesto;
        this.departamento = departamento;
        this.correo = correo;
        this.telefono = telefono;
        this.salario = salario;
        this.fechaIngreso = fechaIngreso;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("id", id);
        m.put("uid", uid);
        m.put("nombre", nombre);
        m.put("apellido", apellido);
        m.put("puesto", puesto);
        m.put("departamento", departamento);
        m.put("correo", correo);
        m.put("telefono", telefono);
        m.put("salario", salario);
        m.put("fechaIngreso", fechaIngreso);
        return m;
    }

    public String nombreCompleto() {
        return (texto(nombre) + " " + texto(apellido)).trim();
    }

    private static String texto(String s) {
        return s == null ? "" : s;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }

    public String getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(String fechaIngreso) { this.fechaIngreso = fechaIngreso; }
}
