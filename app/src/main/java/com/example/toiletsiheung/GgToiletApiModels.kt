package com.example.toiletsiheung

import com.google.gson.annotations.SerializedName

/**
 * 경기데이터드림 "공중화장실 현황(제공표준)" API 응답 구조
 * 서비스 ID: Publtolt
 *
 * JSON 형태:
 * {
 *   "Publtolt": {
 *     "list_total_count": 12345,
 *     "RESULT": { "CODE": "INFO-000", "MESSAGE": "정상 처리되었습니다." },
 *     "row": [ { ... }, { ... } ]
 *   }
 * }
 */
data class GgToiletApiResponse(
    @SerializedName("Publtolt") val publtolt: PubltoltBody?
)

data class PubltoltBody(
    @SerializedName("list_total_count") val totalCount: Int = 0,
    @SerializedName("RESULT") val result: GgResult?,
    @SerializedName("row") val row: List<ToiletRow>?
)

data class GgResult(
    @SerializedName("CODE") val code: String?,
    @SerializedName("MESSAGE") val message: String?
)

data class ToiletRow(
    @SerializedName("PBCTLT_PLC_NM") val name: String?,              // 공중화장실 장소명
    @SerializedName("REFINE_ROADNM_ADDR") val roadAddress: String?,   // 정제 도로명주소
    @SerializedName("REFINE_LOTNO_ADDR") val lotAddress: String?,     // 정제 지번주소
    @SerializedName("REFINE_WGS84_LAT") val latitude: String?,        // 위도
    @SerializedName("REFINE_WGS84_LOGT") val longitude: String?,      // 경도
    @SerializedName("OPEN_TM_INFO") val openHours: String?,           // 개방시간정보
    @SerializedName("MANAGE_INST_NM") val manageOrg: String?          // 관리기관명
) {
    fun bestAddress(): String? =
        roadAddress?.takeIf { it.isNotBlank() } ?: lotAddress?.takeIf { it.isNotBlank() }
}