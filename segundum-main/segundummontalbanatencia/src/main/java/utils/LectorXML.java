package utils;

import java.io.File;
import java.util.List;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAccessType;

import segundum.modelo.Categoria;

public class LectorXML {

    @XmlRootElement(name = "categorias")
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class CategoriaWrapper {
        @XmlElement(name = "categoria")
        private List<Categoria> categorias;

        public List<Categoria> getCategorias() {
            return categorias;
        }

        public void setCategorias(List<Categoria> categorias) {
            this.categorias = categorias;
        }
    }

    /**
     * Parsea un fichero XML usando JAXB y devuelve las categorías raíz (sin padre).
     */
    public List<Categoria> parse(File xmlFile) {
        try {
            JAXBContext context = JAXBContext.newInstance(Categoria.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();

            // Leemos el XML
            Categoria root = (Categoria) unmarshaller.unmarshal(xmlFile);
            List<Categoria> categoriasRaiz = new java.util.ArrayList<>();
            categoriasRaiz.add(root);

            // Validar las categorías antes de establecer relaciones
            validarCategorias(categoriasRaiz);

            // Establecemos las relaciones padre-hijo
            for (Categoria categoria : categoriasRaiz) {
                establecerRelacionesPadreHijo(categoria);
            }

            return categoriasRaiz;

        } catch (JAXBException e) {
            System.err.println("Error al parsear el XML con JAXB: " + e.getMessage());
            throw new RuntimeException("Error al procesar el XML", e);
        } catch (IllegalArgumentException e) {
            System.err.println("Error en los datos del XML: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Establece las relaciones padre-hijo recursivamente
     */
    private void establecerRelacionesPadreHijo(Categoria categoria) {
        for (Categoria subcategoria : categoria.getSubcategorias()) {
            subcategoria.setPadre(categoria);
            establecerRelacionesPadreHijo(subcategoria);
        }
    }

    /**
     * Valida que las categorías cargadas desde el XML sean correctas.
     *
     * @param categorias Lista de categorías raíz.
     * @throws IllegalArgumentException Si se detectan problemas en los datos.
     */
    private void validarCategorias(List<Categoria> categorias) {
        for (Categoria categoria : categorias) {
            if (categoria.getId() == null || categoria.getId().isEmpty()) {
                throw new IllegalArgumentException("La categoría no tiene un ID válido.");
            }
            if (categoria.getNombre() == null || categoria.getNombre().isEmpty()) {
                throw new IllegalArgumentException(
                        "La categoría con ID " + categoria.getId() + " no tiene un nombre válido.");
            }
            validarCategorias(categoria.getSubcategorias());
        }
    }

    // Método auxiliar para imprimir el árbol de categorías
    public void mostrarArbol(List<Categoria> categorias) {
        for (Categoria cat : categorias) {
            mostrarCategoria(cat, 0);
        }
    }

    private void mostrarCategoria(Categoria cat, int nivel) {
        StringBuilder indent = new StringBuilder();
        for (int i = 0; i < nivel; i++) {
            indent.append("  ");
        }
        System.out.println(indent + "|- " + cat.getNombre() + " (ID: " + cat.getId() + ")");
        for (Categoria subcat : cat.getSubcategorias()) {
            mostrarCategoria(subcat, nivel + 1);
        }
    }
}
