package com.teresol.dataaccess.ms.querystores;

public class SystemDateQueries {

    // Read
    public static final String GET_SYSTEM_DATE = "SELECT T_DATE, N_DATE, Y_DATE, UPDATED_BY " +
            "FROM LM1.system_date WHERE BRANCH_CODE = ? WITH UR";

    public static final String CHECK_PENDING_LOANS = "SELECT 1 FROM LM1.cm_loan " +
            "WHERE branch_code = ? AND auth_status = 'PENDING' " +
            "FETCH FIRST 1 ROW ONLY";

    // Update
    public static final String UPDATE_SYSTEM_DATE = "UPDATE LM1.system_date " +
            "SET t_date = ?, n_date = ?, y_date = ?, updated_by = ? " +
            "WHERE branch_code = ?";
}