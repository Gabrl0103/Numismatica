package com.numismatica.dao;

import com.numismatica.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class DataStore {
    private static DataStore instance;

    private final List<Usuario> usuarios  = new ArrayList<>();
    private final List<Pieza>   piezas    = new ArrayList<>();
    private final List<Oferta>  ofertas   = new ArrayList<>();
    private final List<Mensaje> mensajes  = new ArrayList<>();

    private int nextUserId    = 1;
    private int nextPiezaId   = 1;
    private int nextOfertaId  = 1;
    private int nextMensajeId = 1;

    private Usuario usuarioActual;

    // Listeners for real-time UI updates
    private final List<Runnable> cambioListeners = new ArrayList<>();

    private DataStore() { cargarDemos(); }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ─── Listeners ────────────────────────────────────────────
    public void addCambioListener(Runnable r) { cambioListeners.add(r); }
    public void removeCambioListener(Runnable r) { cambioListeners.remove(r); }
    private void notificar() { cambioListeners.forEach(Runnable::run); }

    // ─── Sesión ───────────────────────────────────────────────
    public Usuario getUsuarioActual() { return usuarioActual; }
    public void setUsuarioActual(Usuario u) { usuarioActual = u; }

    // ─── Usuarios ─────────────────────────────────────────────
    public boolean registrar(String nombre, String email, String password) {
        if (email == null || email.trim().isEmpty()) return false;
        if (usuarios.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()))) return false;
        usuarios.add(new Usuario(nextUserId++, nombre.trim(), email.trim().toLowerCase(), password, false));
        notificar();
        return true;
    }

    public Usuario login(String email, String password) {
        if (email == null || password == null) return null;
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email.trim())
                          && u.getPassword().equals(password)
                          && u.isActivo())
                .findFirst().orElse(null);
    }

    public List<Usuario> getUsuarios()         { return Collections.unmodifiableList(usuarios); }
    public String getNombreUsuario(int id)     {
        return usuarios.stream().filter(u -> u.getId() == id)
                .map(Usuario::getNombre).findFirst().orElse("Desconocido");
    }

    public boolean emailExiste(String email) {
        return usuarios.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()));
    }

    public void desactivarUsuario(int id) {
        usuarios.stream().filter(u -> u.getId() == id).findFirst().ifPresent(u -> u.setActivo(false));
        notificar();
    }

    // ─── Piezas ───────────────────────────────────────────────
    public Pieza crearPieza(String nombre, int anio, String pais, String serie,
                             Pieza.Estado estado, Pieza.Tipo tipo,
                             Pieza.Visibilidad vis, String descripcion, double valor) {
        Pieza p = new Pieza(nextPiezaId++, nombre, anio, pais, serie,
                estado, tipo, vis, usuarioActual.getId(), descripcion, valor);
        piezas.add(p);
        notificar();
        return p;
    }

    public void actualizarPieza(Pieza p, String nombre, int anio, String pais, String serie,
                                 Pieza.Estado estado, Pieza.Tipo tipo,
                                 Pieza.Visibilidad vis, String descripcion, double valor) {
        p.setNombre(nombre); p.setAnio(anio); p.setPais(pais); p.setSerie(serie);
        p.setEstado(estado); p.setTipo(tipo); p.setVisibilidad(vis);
        p.setDescripcion(descripcion); p.setValorEstimado(valor);
        notificar();
    }

    public void eliminarPieza(int id) {
        piezas.stream().filter(p -> p.getId() == id).findFirst().ifPresent(p -> p.setActiva(false));
        notificar();
    }

    public void eliminarPiezaAdmin(int id) { eliminarPieza(id); }

    public List<Pieza> getMisPiezas() {
        return piezas.stream()
                .filter(p -> p.isActiva() && p.getPropietarioId() == usuarioActual.getId())
                .sorted(Comparator.comparingInt(Pieza::getId).reversed())
                .collect(Collectors.toList());
    }

    public List<Pieza> buscarPiezas(String q, Pieza.Tipo tipo, Pieza.Estado estado) {
        String qLow = q == null ? "" : q.toLowerCase().trim();
        return piezas.stream()
                .filter(Pieza::isActiva)
                .filter(p -> p.getVisibilidad() == Pieza.Visibilidad.EXHIBICION)
                .filter(p -> p.getPropietarioId() != usuarioActual.getId()) // exclude own pieces
                .filter(p -> qLow.isEmpty()
                        || p.getNombre().toLowerCase().contains(qLow)
                        || String.valueOf(p.getAnio()).contains(qLow)
                        || (p.getPais() != null && p.getPais().toLowerCase().contains(qLow))
                        || (p.getSerie() != null && p.getSerie().toLowerCase().contains(qLow))
                        || p.getDescripcion().toLowerCase().contains(qLow))
                .filter(p -> tipo == null || p.getTipo() == tipo)
                .filter(p -> estado == null || p.getEstado() == estado)
                .sorted(Comparator.comparingInt(Pieza::getId).reversed())
                .collect(Collectors.toList());
    }

    public List<Pieza> getPiezasAdmin() {
        return piezas.stream().filter(Pieza::isActiva)
                .sorted(Comparator.comparingInt(Pieza::getId).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Pieza> getPiezaPorId(int id) {
        return piezas.stream().filter(p -> p.getId() == id && p.isActiva()).findFirst();
    }

    // Stats
    public long countPiezasTipo(Pieza.Tipo tipo) {
        return piezas.stream().filter(p -> p.isActiva()
                && p.getPropietarioId() == usuarioActual.getId()
                && p.getTipo() == tipo).count();
    }
    public long countPiezasPublicas() {
        return piezas.stream().filter(p -> p.isActiva()
                && p.getPropietarioId() == usuarioActual.getId()
                && p.getVisibilidad() == Pieza.Visibilidad.EXHIBICION).count();
    }

    // ─── Ofertas ──────────────────────────────────────────────
    public Oferta crearOferta(int piezaId, double monto, String mensaje) {
        Pieza pieza = getPiezaPorId(piezaId).orElse(null);
        if (pieza == null) return null;
        // Cannot offer on your own piece
        if (pieza.getPropietarioId() == usuarioActual.getId()) return null;
        Oferta o = new Oferta(nextOfertaId++, piezaId,
                usuarioActual.getId(), pieza.getPropietarioId(),
                monto, mensaje,
                pieza.getNombre(),
                usuarioActual.getNombre(),
                getNombreUsuario(pieza.getPropietarioId()));
        ofertas.add(o);
        notificar();
        return o;
    }

    public List<Oferta> getOfertasRecibidas() {
        return ofertas.stream()
                .filter(o -> o.getVendedorId() == usuarioActual.getId())
                .sorted(Comparator.comparing(Oferta::getFecha).reversed())
                .collect(Collectors.toList());
    }

    public List<Oferta> getOfertasEnviadas() {
        return ofertas.stream()
                .filter(o -> o.getCompradorId() == usuarioActual.getId())
                .sorted(Comparator.comparing(Oferta::getFecha).reversed())
                .collect(Collectors.toList());
    }

    public long countOfertasPendientes() {
        return ofertas.stream()
                .filter(o -> o.getVendedorId() == usuarioActual.getId()
                          && o.getEstado() == Oferta.Estado.PENDIENTE)
                .count();
    }

    public void responderOferta(int id, boolean aceptar) {
        ofertas.stream().filter(o -> o.getId() == id).findFirst()
                .ifPresent(o -> o.setEstado(aceptar ? Oferta.Estado.ACEPTADA : Oferta.Estado.RECHAZADA));
        notificar();
    }

    // ─── Mensajes ─────────────────────────────────────────────
    public Mensaje enviarMensaje(int destinatarioId, int ofertaId, String texto) {
        Mensaje m = new Mensaje(nextMensajeId++,
                usuarioActual.getId(), destinatarioId, ofertaId,
                texto, usuarioActual.getNombre());
        mensajes.add(m);
        notificar();
        return m;
    }

    public List<Mensaje> getMensajesDeOferta(int ofertaId) {
        return mensajes.stream()
                .filter(m -> m.getOfertaId() == ofertaId)
                .sorted(Comparator.comparing(Mensaje::getFecha))
                .collect(Collectors.toList());
    }

    public long countMensajesNoLeidos() {
        return mensajes.stream()
                .filter(m -> m.getDestinatarioId() == usuarioActual.getId() && !m.isLeido())
                .count();
    }

    public void marcarMensajesLeidos(int ofertaId) {
        mensajes.stream()
                .filter(m -> m.getOfertaId() == ofertaId
                          && m.getDestinatarioId() == usuarioActual.getId())
                .forEach(m -> m.setLeido(true));
        notificar();
    }

    // ─── Demo data ────────────────────────────────────────────
    private void cargarDemos() {
        // Users
        Usuario admin   = new Usuario(nextUserId++, "Administrador", "admin@numismatica.com", "admin123", true);
        Usuario carlos  = new Usuario(nextUserId++, "Carlos Pérez",  "carlos@email.com",      "123456",   false);
        Usuario maria   = new Usuario(nextUserId++, "María López",   "maria@email.com",        "123456",   false);
        Usuario jorge   = new Usuario(nextUserId++, "Jorge Ruiz",    "jorge@email.com",         "123456",  false);
        usuarios.addAll(Arrays.asList(admin, carlos, maria, jorge));

        // Piezas Carlos (id=2)
        piezas.add(new Pieza(nextPiezaId++, "Peso Colombiano 1959", 1959, "Colombia", "Serie A",
                Pieza.Estado.EXCELENTE, Pieza.Tipo.MONEDA, Pieza.Visibilidad.EXHIBICION, 2,
                "Moneda de un peso colombiano en estado impecable, acuñada en la Casa de la Moneda de Bogotá. Conserva su brillo original.", 85000));
        piezas.add(new Pieza(nextPiezaId++, "Billete 50 Pesos 1972", 1972, "Colombia", "Serie B",
                Pieza.Estado.BUENO, Pieza.Tipo.BILLETE, Pieza.Visibilidad.EXHIBICION, 2,
                "Billete histórico de cincuenta pesos con la imagen de Francisco de Paula Santander. Leve doblez en esquina.", 120000));
        piezas.add(new Pieza(nextPiezaId++, "2 Centavos 1952", 1952, "Colombia", "",
                Pieza.Estado.BUENO, Pieza.Tipo.MONEDA, Pieza.Visibilidad.EXHIBICION, 2,
                "Moneda de dos centavos con pátina original, acuñada durante el gobierno de Laureano Gómez.", 45000));
        piezas.add(new Pieza(nextPiezaId++, "Billete 10 Pesos 1980", 1980, "Colombia", "Serie D",
                Pieza.Estado.EXCELENTE, Pieza.Tipo.BILLETE, Pieza.Visibilidad.PRIVADO, 2,
                "Sin circular. Plancha perfecta con todos sus relieves.", 200000));
        piezas.add(new Pieza(nextPiezaId++, "5 Centavos 1935", 1935, "Colombia", "",
                Pieza.Estado.REGULAR, Pieza.Tipo.MONEDA, Pieza.Visibilidad.EXHIBICION, 2,
                "Moneda de cinco centavos de la República de Colombia. Muestra desgaste normal de uso.", 25000));

        // Piezas María (id=3)
        piezas.add(new Pieza(nextPiezaId++, "Billete 5 Pesos 1961", 1961, "Colombia", "Serie Pasto",
                Pieza.Estado.EXCELENTE, Pieza.Tipo.BILLETE, Pieza.Visibilidad.EXHIBICION, 3,
                "Billete serie Pasto en excelente estado. Raro ejemplar de la emisión regional.", 350000));
        piezas.add(new Pieza(nextPiezaId++, "Centavo 1948", 1948, "Colombia", "",
                Pieza.Estado.REGULAR, Pieza.Tipo.MONEDA, Pieza.Visibilidad.EXHIBICION, 3,
                "Moneda de un centavo de la República de Colombia, muy escasa por su tiraje limitado.", 95000));
        piezas.add(new Pieza(nextPiezaId++, "Billete 1000 Pesos 1990", 1990, "Colombia", "Serie Nueva",
                Pieza.Estado.EXCELENTE, Pieza.Tipo.BILLETE, Pieza.Visibilidad.EXHIBICION, 3,
                "Billete en perfectas condiciones, sin circular. Conserva watermark original.", 180000));
        piezas.add(new Pieza(nextPiezaId++, "20 Centavos 1942", 1942, "Colombia", "",
                Pieza.Estado.BUENO, Pieza.Tipo.MONEDA, Pieza.Visibilidad.PRIVADO, 3,
                "Moneda de veinte centavos acuñada durante la Segunda Guerra Mundial.", 55000));

        // Piezas Jorge (id=4)
        piezas.add(new Pieza(nextPiezaId++, "Billete 500 Pesos 1985", 1985, "Colombia", "Serie C",
                Pieza.Estado.BUENO, Pieza.Tipo.BILLETE, Pieza.Visibilidad.EXHIBICION, 4,
                "Billete quinientos pesos con la imagen del General Santander. Bien conservado.", 90000));
        piezas.add(new Pieza(nextPiezaId++, "10 Centavos 1967", 1967, "Colombia", "",
                Pieza.Estado.EXCELENTE, Pieza.Tipo.MONEDA, Pieza.Visibilidad.EXHIBICION, 4,
                "Moneda de diez centavos en estado de lujo. Sin marcas de circulación.", 65000));
    }
}
