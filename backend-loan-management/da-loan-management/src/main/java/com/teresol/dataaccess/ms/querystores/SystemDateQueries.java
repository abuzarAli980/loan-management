package com.teresol.dataaccess.ms.querystores;

public class SystemDateQueries {

    public static final String GET_SYSTEM_DATE = "SELECT T_DATE, N_DATE, Y_DATE, UPDATED_BY " +
            "FROM LM1.SYSTEM_DATE WHERE BRANCH_CODE = ? WITH UR";

}