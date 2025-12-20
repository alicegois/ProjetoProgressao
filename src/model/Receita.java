package model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "receita")
public class Receita {
    
    private @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;

    private String nome;
    private String ingredientes;
    private String modoPreparo;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    private boolean favoritar; // if true, this recipe is in the "favorites" list

    // Construtor padrão exigido pelo JPA
    public Receita() {}

    public Receita(Long id, String nome, String ingredientes, String modoPreparo, Categoria categoria) {
        this.id = id;
        this.nome = nome;
        this.ingredientes = ingredientes;
        this.modoPreparo = modoPreparo;
        this.categoria = categoria;
        this.favoritar = false;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
    public String getIngredientes() {
        return ingredientes;
    }

    public String getModoPreparo() {
        return modoPreparo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public boolean isFavorita() {
        return favoritar;
    }

    // Setters
    public void setFavorita(boolean favorita) {
        this.favoritar = favorita;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setIngredientes(String ingredientes) {
        this.ingredientes = ingredientes;
    }

    public void setModoPreparo(String modoPreparo) {
        this.modoPreparo = modoPreparo;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        // Human-readable representation used by console UI
        return "ID: " + id +
               "\nNome: " + nome +
               "\nCategoria: " + (categoria != null ? categoria.getNome() : "N/A") +
               "\nIngredientes:\n" + ingredientes +
               "\nModo de Preparo:\n" + modoPreparo +
               "\nSTATUS: " + (favoritar ? "FAVORITA" : "Normal") +
               "\n--------------------";
    }
}