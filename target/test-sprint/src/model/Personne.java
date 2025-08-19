package model;
import java.util.*;
public class Personne {
    Integer numero;
    Date naissance;
    public Personne()
    {}
    public Integer getNumero()
    {
        return this.numero;
    }
    public Date getNaissance()
    {
        return this.naissance;
    }
    public Personne(Integer numero,Date naissance)
    {
        this.numero = numero;
        this.naissance = naissance;
    }
}
