package  group.project.neighborhood_sharing_app.controller

import group.project.neighborhood_sharing_app.service.CreateItemRequest
import group.project.neighborhood_sharing_app.service.ItemCatalogResponse
import group.project.neighborhood_sharing_app.service.ItemResponse
import group.project.neighborhood_sharing_app.service.ItemService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.Instant

@RestController
@RequestMapping("/api/items")
class ItemController(private val itemService: ItemService) {

    @GetMapping
    fun getCatalog(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) q: String?,
        @RequestParam(name = "category", required = false) categoryId: Long?,
        @RequestParam(name = "from", required = false) from: Instant?,
        @RequestParam(name = "to", required = false) to: Instant?
    ): List<ItemCatalogResponse> {
        val userId = jwt.subject?.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token subject")

        return itemService.getCatalog(
            userId = userId,
            query = q,
            categoryId = categoryId,
            from = from,
            to = to
        )
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createItem(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateItemRequest
    ): ItemResponse {
        val userId = jwt.subject?.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token subject")
        return itemService.createItem(userId, request)
    }

}