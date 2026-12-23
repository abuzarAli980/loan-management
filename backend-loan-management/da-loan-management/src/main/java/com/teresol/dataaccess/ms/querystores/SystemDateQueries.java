package com.teresol.dataaccess.ms.querystores;

public class SystemDateQueries {

    // Read
    public static final String GET_SYSTEM_DATE = "SELECT T_DATE, N_DATE, Y_DATE, UPDATED_BY " +
            "FROM LM1.system_date WHERE BRANCH_CODE = ? WITH UR";

    // Update
    public static final String UPDATE_SYSTEM_DATE = "UPDATE LM1.system_date " +
            "SET t_date = ?, n_date = ?, y_date = ?, updated_by = ? " +
            "WHERE branch_code = ?";
}