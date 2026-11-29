package com.navarro.showcase.data.mapper

import com.navarro.showcase.data.remote.dto.ImageDto
import com.navarro.showcase.data.remote.dto.SearchResultDto
import com.navarro.showcase.data.remote.dto.ShowDto
import com.navarro.showcase.domain.model.TvShow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShowMapperTest {

    private val completeDto = ShowDto(
        id = 9551,
        name = "Postman Pat",
        url = "https://www.tvmaze.com/shows/9551/postman-pat",
        image = ImageDto(medium = "https://img/medium.jpg", original = "https://img/original.jpg"),
        summary = "<p><b>Postman Pat</b> is a postman.</p>",
    )

    @Test
    fun `mapeia todos os campos de um show completo`() {
        val expected = TvShow(
            id = 9551,
            name = "Postman Pat",
            imageUrl = "https://img/medium.jpg",
            summaryHtml = "<p><b>Postman Pat</b> is a postman.</p>",
            pageUrl = "https://www.tvmaze.com/shows/9551/postman-pat",
        )

        assertEquals(expected, completeDto.toDomain())
    }

    @Test
    fun `usa a imagem original quando a medium não existe`() {
        val dto = completeDto.copy(image = ImageDto(medium = null, original = "https://img/original.jpg"))

        assertEquals("https://img/original.jpg", dto.toDomain().imageUrl)
    }

    @Test
    fun `campos opcionais ausentes viram null`() {
        val dto = ShowDto(id = 1, name = "Lastman")

        val show = dto.toDomain()

        assertNull(show.imageUrl)
        assertNull(show.summaryHtml)
        assertNull(show.pageUrl)
    }

    @Test
    fun `textos vazios ou em branco viram null`() {
        val dto = completeDto.copy(
            url = "",
            image = ImageDto(medium = "  ", original = null),
            summary = "   ",
        )

        val show = dto.toDomain()

        assertNull(show.imageUrl)
        assertNull(show.summaryHtml)
        assertNull(show.pageUrl)
    }

    @Test
    fun `remove espaços extras do nome`() {
        val dto = completeDto.copy(name = "  Postman Pat  ")

        assertEquals("Postman Pat", dto.toDomain().name)
    }

    @Test
    fun `lista de resultados da busca é convertida mantendo a ordem`() {
        val results = listOf(
            SearchResultDto(score = 0.9, show = completeDto),
            SearchResultDto(score = 0.5, show = ShowDto(id = 2, name = "Lastman")),
        )

        assertEquals(listOf(9551, 2), results.toDomain().map { it.id })
    }
}
