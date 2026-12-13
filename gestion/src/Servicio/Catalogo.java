package Servicio;


public class Catalogo {
    public static final String[] CATEGORIAS = {"Accesorio", "Papelería", "Textil"};
    public static final String[] TAMANOS_DISENO = {"Pequeño", "Mediano", "Grande"};
    public static final String[] CONTENIDOS = {"Texto", "Imagen", "Texto e imagen"};
    public static final String[] MATERIALES_EMPAQUE = {"Caja de cartón", "Bolsa de papel", "Caja de madera", "Sin empaque"};
    public static final String[] TAMANOS_EMPAQUE = {"Pequeño", "Mediano", "Grande"};
    public static final String[] ESTADOS = {"En diseño", "En producción", "Listo para entrega", "Entregado"};

    public static String nombreVariante(String categoria) {
        String nombre = "Material";
        if (categoria.equals("Papelería")) {
            nombre = "Tamaño";
        } else if (categoria.equals("Textil")) {
            nombre = "Tela";
        }
        return nombre;
    }

    public static String[] variantes(String categoria) {
        String[] opciones;
        if (categoria.equals("Papelería")) {
            opciones = new String[] {"Pequeño", "Mediano", "Grande"};
        } else if (categoria.equals("Textil")) {
            opciones = new String[] {"Poliéster", "Algodón", "Lona"};
        } else {
            opciones = new String[] {"Cerámica", "Acrílico", "Metal"};
        }
        return opciones;
    }
}
