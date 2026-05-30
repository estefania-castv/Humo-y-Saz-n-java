package com.humosazon.domain.model;


public abstract class Entidad {
    protected int id;

    public Entidad(int id) {
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @Override
    public abstract String toString();
}
