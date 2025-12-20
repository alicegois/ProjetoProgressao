package model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categoria")
public class Categoria {

   private @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;

   private String nome;

   // New field: descricao
   private String descricao;

   // Construtor padrão (JPA exige um construtor sem argumentos)
   public Categoria() {}
   // Construtor para criação de objetos (sem id, será gerado)
   public Categoria(String nome) {
       this.nome = nome;
   }

   // Construtor para objetos já existentes (útil para testes/serviço in-memory antigo)
   public Categoria(Long id, String nome) {
       this.id = id;
       this.nome = nome;
   }
   // Getters e Setters
   public Long getId() {
       return id;
   }
   public void setId(Long id) {
       this.id = id;
   }

   public String getNome() {
       return nome;
   }
   public void setNome(String nome) {
       this.nome = nome;
   }

   // Descricao getter/setter
   public String getDescricao() {
       return descricao;
   }

   public void setDescricao(String descricao) {
       this.descricao = descricao;
   }
   @Override
   public String toString() {
       return "ID: " + id + ", Nome: " + nome + (descricao != null && !descricao.isEmpty() ? ", Descricao: " + descricao : "");
   }
}