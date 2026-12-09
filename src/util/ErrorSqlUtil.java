/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.sql.SQLException;
/**
 *
 * @author matam
 */
public final class ErrorSqlUtil {

    private ErrorSqlUtil() {
    }

    public static String traducir(SQLException e) {

        return switch (e.getErrorCode()) {

            case 1062 ->
                "Ya existe un registro con esos datos.";

            case 1451 ->
                "No se puede eliminar el registro porque tiene datos asociados.";

            case 1452 ->
                "El registro relacionado no existe.";

            case 1045 ->
                "Acceso denegado a la base de datos.";

            case 1049 ->
                "No se encontró la base de datos.";

            case 1406 ->
                "Uno de los campos supera la longitud permitida.";

            case 1205, 1213 ->
                "Conflicto de concurrencia. Intente nuevamente.";

            case 1644 ->
                e.getMessage();

            default ->
                "Error en la base de datos. Verifique la conexión y los datos.";
        };
    }
}