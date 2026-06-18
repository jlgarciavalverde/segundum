package segundum.modelo;

import java.util.List;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Table;
import javax.xml.bind.annotation.*;

@XmlRootElement(name = "categoria")
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "categoria")
public class Categoria implements Serializable {
    @Id
    @Column(name = "id")
    @XmlAttribute
    private String id;

    @Column(name = "nombre")
    @XmlElement(required = true)
    private String nombre;

    @Lob
    @Column(name = "descripcion")
    @XmlElement
    private String descripcion;

    @Lob
    @Column(name = "ruta")
    @XmlAttribute(name = "ruta")
    private String ruta;

    // Varias subcategorías pueden tener el mismo padre y sólo uno
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "padre_id")
    @XmlTransient
    private Categoria padre;

    // Un padre puede tener varias subcategorías
    @OneToMany(mappedBy = "padre", cascade = CascadeType.ALL, orphanRemoval = true)
    @XmlElement(name = "categoria")
    private List<Categoria> subcategorias = new ArrayList<>();

    public Categoria() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }


    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public List<Categoria> getSubcategorias() {
        return subcategorias;
    }

    public void setSubcategorias(List<Categoria> subcategorias) {
        this.subcategorias = (subcategorias != null) ? subcategorias : new ArrayList<>();
    }

    // Añade subcategoria solo si no es null y no existe ya en la lista
    public void addSubcategoria(Categoria subcategoria) {
        if (subcategoria != null && !subcategorias.contains(subcategoria)) {
            subcategorias.add(subcategoria);
        }
    }

    // Elimina subcategoria solo si existe en la lista
    public void removeSubcategoria(Categoria subcategoria) {
        if (subcategoria != null && subcategorias.contains(subcategoria)) {
            subcategorias.remove(subcategoria);
        }
    }

    @Override
    public String toString() {
        return "Categoria{" +
                "id='" + id + '\'' +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", ruta='" + ruta + '\'' +
                ", subcategorias=" + subcategorias +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Categoria))
            return false;
        Categoria categoria = (Categoria) o;
        return id.equals(categoria.id) && nombre.equals(categoria.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre);
    }

    public Categoria getPadre() {
        return padre;
    }

    public void setPadre(Categoria padre) {
        this.padre = padre;
    }

    public Object getCategoriaPadre() {
        return padre;
    }
}