package com.example.toiletsiheung

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 경기데이터드림 "공중화장실 현황(제공표준)" API에서
 * 주소에 "시흥시"가 포함된 데이터만 걸러서 Restroom 리스트로 반환하는 저장소.
 */
object SiheungRestroomRepository {

    private const val TARGET_KEYWORD = "시흥시"
    private const val PAGE_SIZE = 1000
    private const val MAX_PAGES = 30

    suspend fun fetchSiheungRestrooms(
        onProgress: ((checked: Int, total: Int) -> Unit)? = null
    ): List<Restroom> = withContext(Dispatchers.IO) {

        val restrooms = mutableListOf<Restroom>()
        var pageIndex = 1
        var totalCount = Int.MAX_VALUE
        var checkedSoFar = 0

        while (pageIndex <= MAX_PAGES && checkedSoFar < totalCount) {
            val response = RetrofitClient.ggToiletApi.getToilets(
                key = ApiKeys.GG_DATA_KEY,
                pageIndex = pageIndex,
                pageSize = PAGE_SIZE
            )

            val body = response.publtolt
            totalCount = body?.totalCount ?: 0
            val rows = body?.row ?: emptyList()

            if (rows.isEmpty()) break

            for (row in rows) {
                val address = row.bestAddress()
                if (address != null && address.contains(TARGET_KEYWORD)) {
                    val lat = row.latitude?.toDoubleOrNull()
                    val lng = row.longitude?.toDoubleOrNull()

                    if (lat != null && lng != null && lat != 0.0 && lng != 0.0) {
                        restrooms.add(
                            Restroom(
                                name = row.name ?: "이름 미상 화장실",
                                address = address,
                                latitude = lat,
                                longitude = lng,
                                openHours = row.openHours ?: "개방시간 정보 없음"
                            )
                        )
                    }
                }
            }

            checkedSoFar += rows.size
            onProgress?.invoke(checkedSoFar, totalCount)
            pageIndex++
        }

        restrooms
    }
}