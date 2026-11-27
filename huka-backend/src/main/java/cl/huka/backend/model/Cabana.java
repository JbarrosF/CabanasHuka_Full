package cl.huka.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cabanas")
@Getter @Setter @NoArgsConstructor
public class Cabana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador legible usado en las URLs del frontend (roble, araucaria...). */
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String capacidad;

    @Column(nullable = false)
    private int maxHuespedes;

    /** Precio por noche en CLP. */
    @Column(nullable = false)
    private int precio;

    @Column(length = 500)
    private String descripcion;

    @Column(length = 1000)
    private String imagen;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cabana_servicios", joinColumns = @JoinColumn(name = "cabana_id"))
    @Column(name = "servicio")
    private List<String> servicios = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCabana estado = EstadoCabana.DISPONIBLE;
}
