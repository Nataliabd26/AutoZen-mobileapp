<?php
// Recojo todos los datos de la base de datos para hacer la conexión
$conexion = "mysql:dbname=AutoZen;host=127.0.0.1;port=3306";
$usuario = "root";
$password = "1234";

try {
    //Hago la conexion a la base de datos
    $db= new PDO($conexion,$usuario, $password);

    return $db;

} catch (PDOException $e) {
    echo "Error en la base de datos ".$e->getMessage();
}

?>
