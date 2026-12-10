
package com.example.copera.data.repository

import android.content.Context
import android.net.Uri
import com.example.copera.data.model.*
import com.example.copera.data.remote.ApiClient
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProductRepository {

    // ==========================================
    // HELPER
    // ==========================================

    private fun textPart(value: String): RequestBody {
        return value.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    private fun createImagePart(
        context: Context,
        uri: Uri?
    ): MultipartBody.Part? {
        if (uri == null) return null

        val contentResolver = context.contentResolver

        val mimeType = contentResolver.getType(uri)
            ?: "image/jpeg"

        val fileName = uri.lastPathSegment
            ?.substringAfterLast("/")
            ?.takeIf { it.isNotBlank() }
            ?: "product_image.jpg"

        val bytes = contentResolver.openInputStream(uri)?.use {
            it.readBytes()
        } ?: throw Exception("Gambar tidak dapat dibaca.")

        val requestBody = bytes.toRequestBody(
            mimeType.toMediaTypeOrNull()
        )

        return MultipartBody.Part.createFormData(
            "image",
            fileName,
            requestBody
        )
    }

    private fun errorMessage(
        errorBody: String?,
        fallback: String
    ): String {
        return errorBody
            ?.takeIf { it.isNotBlank() }
            ?: fallback
    }


    // ==========================================
    // GET PRODUCTS
    // ==========================================

    suspend fun getProducts(
        search: String? = null,
        status: String? = null,
        categoryId: Int? = null
    ): Result<List<Product>> {
        return try {
            val allProducts = mutableListOf<Product>()
            var currentPage = 1
            var lastPage = 1

            do {
                val response = ApiClient.apiService.getProducts(
                    page = currentPage,
                    search = search?.takeIf { it.isNotBlank() },
                    status = status,
                    categoryId = categoryId
                )

                if (!response.isSuccessful) {
                    throw Exception(
                        "Gagal mengambil produk: HTTP ${response.code()}"
                    )
                }

                val body = response.body()

                if (body?.success != true) {
                    throw Exception(
                        body?.message ?: "Gagal mengambil data produk."
                    )
                }

                allProducts.addAll(body.data.data)
                lastPage = body.data.lastPage
                currentPage++

            } while (currentPage <= lastPage)

            Result.success(allProducts)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // GET CATEGORIES
    // ==========================================

    suspend fun getCategories(): Result<List<ProductCategory>> {
        return try {
            val response = ApiClient.apiService.getCategories()

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    Result.success(body.data)
                } else {
                    Result.failure(
                        Exception(
                            body?.message ?: "Gagal mengambil kategori."
                        )
                    )
                }
            } else {
                Result.failure(
                    Exception(
                        "Gagal mengambil kategori: HTTP ${response.code()}"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // GET UNITS
    // ==========================================

    suspend fun getUnits(): Result<List<UnitData>> {
        return try {
            val response = ApiClient.apiService.getUnits()

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    Result.success(body.data)
                } else {
                    Result.failure(
                        Exception(
                            body?.message ?: "Gagal mengambil satuan."
                        )
                    )
                }
            } else {
                Result.failure(
                    Exception(
                        "Gagal mengambil satuan: HTTP ${response.code()}"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // GET PRODUCT DETAIL
    // ==========================================

    suspend fun getProductDetail(id: Int): Result<Product> {
        return try {
            val response = ApiClient.apiService.getProductDetail(id)

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail produk: HTTP ${response.code()}"
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Detail produk tidak ditemukan."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // SAVE PRODUCT - COMPATIBILITY
    // Fungsi lama tetap tersedia agar pemanggil
    // yang sudah ada tidak perlu langsung diubah.
    // ==========================================

    suspend fun saveProduct(
        id: Int?,
        request: ProductRequest
    ): Result<String> {
        return saveProductInternal(
            context = null,
            id = id,
            request = request,
            imageUri = null,
            removeImage = false
        ).map { it.second }
    }

    suspend fun saveProduct(
        context: Context,
        id: Int?,
        request: ProductRequest,
        imageUri: Uri?,
        removeImage: Boolean = false
    ): Result<String> {
        return saveProductInternal(
            context = context,
            id = id,
            request = request,
            imageUri = imageUri,
            removeImage = removeImage
        ).map { it.second }
    }


    // ==========================================
    // SAVE PRODUCT - RETURN PRODUCT DATA
    // ==========================================

    suspend fun saveProductWithData(
        context: Context,
        id: Int?,
        request: ProductRequest,
        imageUri: Uri?,
        removeImage: Boolean = false
    ): Result<Pair<Product, String>> {
        return saveProductInternal(
            context = context,
            id = id,
            request = request,
            imageUri = imageUri,
            removeImage = removeImage
        )
    }


    private suspend fun saveProductInternal(
        context: Context?,
        id: Int?,
        request: ProductRequest,
        imageUri: Uri?,
        removeImage: Boolean
    ): Result<Pair<Product, String>> {
        return try {
            val imagePart = if (imageUri != null) {
                if (context == null) {
                    throw Exception("Konteks aplikasi tidak tersedia.")
                }

                createImagePart(context, imageUri)
            } else {
                null
            }

            val response = if (id == null) {
                ApiClient.apiService.createProductMultipart(
                    categoryId = textPart(request.categoryId.toString()),
                    unitId = textPart(request.unitId.toString()),
                    sku = textPart(request.sku),
                    name = textPart(request.name),
                    description = textPart(request.description ?: ""),
                    isActive = textPart(
                        if (request.isActive) "1" else "0"
                    ),
                    image = imagePart
                )
            } else {
                ApiClient.apiService.updateProductMultipart(
                    id = id,
                    method = textPart("PUT"),
                    categoryId = textPart(request.categoryId.toString()),
                    unitId = textPart(request.unitId.toString()),
                    sku = textPart(request.sku),
                    name = textPart(request.name),
                    description = textPart(request.description ?: ""),
                    isActive = textPart(
                        if (request.isActive) "1" else "0"
                    ),
                    removeImage = textPart(
                        if (removeImage) "1" else "0"
                    ),
                    image = imagePart
                )
            }

            if (!response.isSuccessful) {
                throw Exception(
                    errorMessage(
                        response.errorBody()?.string(),
                        "Gagal menyimpan produk: HTTP ${response.code()}"
                    )
                )
            }

            val body = response.body()

            if (body?.success != true || body.data == null) {
                throw Exception(
                    body?.message ?: "Gagal menyimpan produk."
                )
            }

            Result.success(
                Pair(
                    body.data,
                    body.message ?: "Produk berhasil disimpan."
                )
            )

        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // CREATE PRODUCT WITH OPTIONAL INITIAL STOCK
    // Endpoint: POST products/with-initial-stock
    // ==========================================

    suspend fun createProductWithInitialStock(
        context: Context,
        request: ProductRequest,
        imageUri: Uri?,
        unitConversions: List<ProductUnitConversionRequest> = emptyList(),
        initialStock: InitialStockRequest? = null
    ): Result<Pair<Product, String>> {
        return try {
            val imagePart = createImagePart(context, imageUri)
            val gson = Gson()

            val response = ApiClient.apiService.createProductWithInitialStock(
                categoryId = textPart(request.categoryId.toString()),
                unitId = textPart(request.unitId.toString()),
                name = textPart(request.name),

                description = request.description
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                isActive = textPart(
                    if (request.isActive) "1" else "0"
                ),

                brand = request.brand
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                model = request.model
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                type = request.type
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                color = request.color
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                size = request.size
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                specifications = request.specifications
                    ?.takeIf { it.isNotBlank() }
                    ?.let { textPart(it) },

                unitConversions = textPart(
                    gson.toJson(unitConversions)
                ),

                initialStock = initialStock?.let {
                    textPart(gson.toJson(it))
                },

                image = imagePart
            )

            if (!response.isSuccessful) {
                throw Exception(
                    errorMessage(
                        response.errorBody()?.string(),
                        "Gagal menambahkan produk: HTTP ${response.code()}"
                    )
                )
            }

            val body = response.body()

            if (body?.success != true || body.data?.product == null) {
                throw Exception(
                    body?.message ?: "Gagal menambahkan produk."
                )
            }

            Result.success(
                Pair(
                    body.data.product,
                    body.message ?: "Produk berhasil ditambahkan."
                )
            )

        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // PRODUCT UNIT CONVERSIONS
    // ==========================================

    suspend fun getProductUnitConversions(
        productId: Int
    ): Result<ProductUnitConversionsData> {
        return try {
            val response = ApiClient.apiService
                .getProductUnitConversions(productId)

            if (!response.isSuccessful) {
                throw Exception(
                    errorMessage(
                        response.errorBody()?.string(),
                        "Gagal mengambil konversi satuan: HTTP ${response.code()}"
                    )
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Data konversi satuan tidak ditemukan."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // Menambahkan satuan alternatif baru.
    suspend fun createProductUnitConversion(
        productId: Int,
        request: ProductUnitConversionRequest
    ): Result<ProductUnitConversion> {
        return try {
            val response = ApiClient.apiService
                .createProductUnitConversion(productId, request)

            if (!response.isSuccessful) {
                throw Exception(
                    errorMessage(
                        response.errorBody()?.string(),
                        "Gagal menambahkan konversi satuan: HTTP ${response.code()}"
                    )
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal menambahkan konversi satuan."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // Mengubah satuan alternatif yang sudah ada.
    suspend fun updateProductUnitConversion(
        productId: Int,
        conversionId: Int,
        request: ProductUnitConversionRequest
    ): Result<ProductUnitConversion> {
        return try {
            val response = ApiClient.apiService
                .updateProductUnitConversion(
                    productId,
                    conversionId,
                    request
                )

            if (!response.isSuccessful) {
                throw Exception(
                    errorMessage(
                        response.errorBody()?.string(),
                        "Gagal memperbarui konversi satuan: HTTP ${response.code()}"
                    )
                )
            }

            val body = response.body()

            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal memperbarui konversi satuan."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // Menghapus satuan alternatif.
    suspend fun deleteProductUnitConversion(
        productId: Int,
        conversionId: Int
    ): Result<String> {
        return try {
            val response = ApiClient.apiService
                .deleteProductUnitConversion(productId, conversionId)

            if (!response.isSuccessful) {
                throw Exception(
                    errorMessage(
                        response.errorBody()?.string(),
                        "Gagal menghapus konversi satuan: HTTP ${response.code()}"
                    )
                )
            }

            val body = response.body()

            if (body?.success == true) {
                Result.success(
                    body.message ?: "Konversi satuan berhasil dihapus."
                )
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: "Gagal menghapus konversi satuan."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // ==========================================
    // DELETE PRODUCT
    // ==========================================

    suspend fun deleteProduct(id: Int): Result<String> {
        return try {
            val response = ApiClient.apiService.deleteProduct(id)

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    Result.success(
                        body.message ?: "Produk berhasil dihapus."
                    )
                } else {
                    Result.failure(
                        Exception(
                            body?.message ?: "Gagal menghapus produk."
                        )
                    )
                }
            } else {
                val error = response.errorBody()?.string()

                Result.failure(
                    Exception(
                        errorMessage(
                            error,
                            "Produk tidak dapat dihapus: HTTP ${response.code()}"
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
