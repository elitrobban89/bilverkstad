package se.bilverkstad.model;
import jakarta.persistence.*;
import java.math.BigDecimal; //Behövs för priset

@Entity
@Table(name = "servicetyp")
public class Servicetyp {
    @Id //Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //DB räknar upp värdet själv
    @Column(name = "id") //Eftersom kolumnen heter servicetyp_id och inte id
    private Integer id;
}
