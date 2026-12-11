package coopetica.modelo;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author 10122
 */

public abstract class Cuenta {

    private String numeroCuenta;
    private double saldo;

  
    public Cuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
        this.saldo = 0;
    }

 
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

   
    public double getSaldo() {
        return saldo;
    }

  
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

   
    public void depositar(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto tiene que ser mayor a 0");
        }
        saldo = saldo + monto;
    }

   
    public abstract void retirar(double monto);

    
    @Override
    public String toString() {
        return "Cuenta " + numeroCuenta + "// saldo: " + saldo;
    }
}