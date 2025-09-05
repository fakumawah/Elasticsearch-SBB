package ch.sbb.elasticsearch.services


fun main() {
    val service = ch.sbb.elasticsearch.services.ElasticsearchService()
//    val response = service.readIndex("aboindex")
//    response.hits.hits.forEach { hit ->
//        println(hit.sourceAsString)
//    }
    service.close()
}
