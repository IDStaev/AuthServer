package bg.sofia.uni.fmi.authserver.command;

public enum CommandType {
    REGISTER,
    LOGIN,
    LOGOUT,
    UPDATE_USER,
    RESET_PASSWORD,
    ADD_ADMIN_USER,
    REMOVE_ADMIN_USER,
    DELETE_USER,
    UNKNOWN
}
