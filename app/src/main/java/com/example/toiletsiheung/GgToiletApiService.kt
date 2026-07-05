package com.example.toiletsiheung

import retrofit2.http.GET
import retrofit2.http.Query

interface GgToiletApiService {

    /**
     * 경기데이터드림 - 공중화장실 현황(제공표준)
     * https://openapi.gg.go.kr/Publtolt
     */
    @GET("Publtolt")
    suspend fun getToilets(
        @Query("KEY") key: String,
        @Query("Type") type: String = "json",
        @Query("pIndex") pageIndex: Int,
        @Query("pSize") pageSize: Int
    ): GgToiletApiResponse
}