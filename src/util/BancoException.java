/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author matam
 */
public class BancoException extends Exception {

    public BancoException(String mensaje) {
        super(mensaje);
    }

    public BancoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}