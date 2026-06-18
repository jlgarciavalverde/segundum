package segundum.modelo;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Lob;
import javax.persistence.Embeddable;

@Embeddable
public class LugarDeRecogida {
	@Lob 
    @Column(name = "LUGAR_DESCRIPCION") 
    private String descripcion;

    
    @Column(name = "LUGAR_LONGITUD") 
    private double longitud;

   
    @Column(name = "LUGAR_LATITUD") 
    private double latitud;

    public LugarDeRecogida() {
        
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getLongitud() {
        return longitud;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    @Override
    public String toString() {
        return "LugarDeRecogida{" +
                "descripcion='" + descripcion + '\'' +
                ", longitud=" + longitud +
                ", latitud=" + latitud +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LugarDeRecogida)) return false;
        LugarDeRecogida that = (LugarDeRecogida) o;
        return longitud == that.longitud &&
                latitud == that.latitud &&
                Objects.equals(descripcion, that.descripcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(descripcion, longitud, latitud);
    }
}