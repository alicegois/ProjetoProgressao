package model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {
 
   private @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;

   private String nome;
   private String email;
   private String senha;

   // Construtor padrão exigido pelo JPA
   public Usuario() {}

   // é usado para criar novas instâncias (objetos) de Usuario, inicializando seus atributos
   public Usuario(String nome, String email, String senha) {
       this.nome = nome;
       this.email = email;
       this.senha = senha;
   }

   // Construtor com id (útil ao carregar do banco ou para testes)
   public Usuario(Long id, String nome, String email, String senha) {
       this.id = id;
       this.nome = nome;
       this.email = email;
       this.senha = senha;
   }

   // lendo os valores dos atributos
   public Long getId() {
       return id;
   }
   public String getNome() {
       return nome;
   }
   public String getEmail() {
       return email;
   }
   public String getSenha() {
       return senha;
   }
   //o método set é oq permite a alteração dos dados
   public void setId(Long id) {
       this.id = id;
   }
   public void setNome(String nome) {
       this.nome = nome;
   }
   public void setEmail(String email) {
       this.email = email;
   }
   public void setSenha(String senha) {
       this.senha = senha;
   }
   //retorna uma representação em String do objeto, tornando-o legível no console
   @Override
   public String toString() {
       return "ID: " + id + ", Nome: " + nome + ", Email: " + email;
   }
}