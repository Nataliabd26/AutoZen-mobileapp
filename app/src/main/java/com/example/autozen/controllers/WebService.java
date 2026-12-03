package com.example.autozen.controllers;

public class WebService {

    // URL base de la API (emulador Android hacia localhost)
    public static final String RAIZ = "http://10.0.2.2";

    // Actualizar contraseñas
    public static final String UPDATE_PASSWORD = "update_Password.php";

    /* ==========================
            Clientes
     ==========================*/
    public static final String LOGIN = "/android/usuarios/login.php";
    public static final String SIGNUP = "/android/usuarios/signup.php";
    public static final String RECOVER = "/android/usuarios/recover.php";
    public static final String MODIFY = "/android/usuarios/modify.php";
    public static final String GET_USERS = "/android/usuarios/getUsers.php";
    public static final String GET_USER_BY_ID = "/android/usuarios/getUserById.php";
    public static final String UPDATE_USER = "/android/usuarios/updateUser.php";

    /* ==========================
            Trabajadores
     ==========================*/
    public static final String WORKER_LOGIN = "/android/trabajadores/login.php";
    public static final String GET_WORKERS = "/android/trabajadores/getWorkers.php";
    public static final String ADD_WORKERS = "/android/trabajadores/addWorker.php";
    public static final String UPDATE_WORKER = "/android/trabajadores/updateWorker.php";
    public static final String GET_WORKER_BY_ID = "/android/trabajadores/getWorkerById.php";
    public static final String DELETE_WORKER = "/android/trabajadores/deleteWorker.php";

    /* ==========================
            Vehículos
     ==========================*/
    public static final String ADD_CAR = "/android/vehiculos/addVehicle.php";
    public static final String DELETE_CAR = "/android/vehiculos/deleteVehicle.php";
    public static final String GET_CARS = "/android/vehiculos/getVehicle.php";

    /* ==========================
             Favoritos
      ==========================*/
    public static final String ADD_FAVORITE = "/android/favoritos/addFavorite.php";
    public static final String REMOVE_FAVORITE = "/android/favoritos/removeFavorite.php";
    public static final String GET_FAVORITES = "/android/favoritos/getFavorites.php";

    /* ==========================
              Filiales
       ==========================*/
    public static final String GET_FILIALS = "/android/filiales/getFiliales.php";

    public static final String GET_FILIAL_BY_ID = "/android/filiales/getFilial.php";
    public static final String ADD_FILIAL = "/android/filiales/addFilial.php";
    public static final String EDIT_FILIAL = "/android/filiales/editFilial.php";
    public static final String DELETE_FILIAL = "/android/filiales/deleteFilial.php";

    /* ==========================
            Reservas
     ==========================*/
    public static final String GET_RESERVATIONS = "/android/reservas/getReservations.php";
    public static final String ADD_RESERVATION = "/android/reservas/addReservation.php";
    public static final String UPDATE_RESERVATIONS = "/android/reservas/updateReservation.php";
    public static final String DELETE_RESERVATION = "/android/reservas/deleteReservation.php";
    public static final String GET_USER_RESERVATIONS = "/android/reservas/getUserReservations.php";
    public static final String GET_RESERVATIONS_BY_FILIAL = "/android/reservas/getReservationsByFilial.php";

    /* ==========================
            Mensajes
     ==========================*/
    public static final String GET_MESSAGES = "/android/mensajes/getMessages.php";
    public static final String MARK_AS_READ = "/android/mensajes/markAsRead.php";
    public static final String DELETE_MESSAGE = "/android/mensajes/deleteMessage.php";
    public static final String SEND_REPLY = "/android/mensajes/sendReply.php";
    public static final String SEND_CLIENT_MESSAGE = "/android/mensajes/sendClientMessage.php";
    public static final String GET_CLIENT_MESSAGE = "/android/mensajes/getClientMessage.php";




}
