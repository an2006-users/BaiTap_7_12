# Bài 5 – GraphQL API + AJAX + Thymeleaf (Spring Boot 3)

Môn Lập trình Web (WEBPR330479) – HCMUTE.

API viết bằng **GraphQL** (`spring-boot-starter-graphql`) cho 2 bảng **Product** và **Category**.
Các trang **Thymeleaf** chỉ trả về khung HTML; toàn bộ dữ liệu được nạp bằng **AJAX (jQuery)** gửi query/mutation tới `POST /graphql`.

## Chức năng

| Trang | URL | Chức năng |
|---|---|---|
| Home | `/` | Hiển thị tất cả product, giá **từ thấp đến cao** (`productsSortedByPrice`) |
| Home | `/` (bấm 1 danh mục) | Hiển thị tất cả product của **01 category** (`productsByCategory`) |
| Quản lý Product | `/admin/products` | Thêm / sửa / xóa, tìm kiếm theo tên, lọc theo category, sắp xếp, **phân trang** |
| Quản lý Category | `/admin/categories` | Thêm / sửa / xóa, tìm kiếm theo tên, **phân trang** |
| GraphiQL | `/graphiql` | Giao diện thử API giống trong bài giảng |
| H2 console | `/h2-console` | Xem CSDL (JDBC URL: `jdbc:h2:file:./data/ltwdb`, user `sa`) |

## Chạy project

Yêu cầu: JDK 17+ và Maven (hoặc mở bằng IntelliJ / Eclipse / STS rồi chạy `GraphqlProductCategoryApplication`).

```bash
mvn spring-boot:run
```

Mở http://localhost:8080. Lần chạy đầu tự thêm dữ liệu mẫu (3 category, 12 product).

Mặc định dùng H2 (lưu ở thư mục `./data`, không cần cài gì). Muốn dùng **SQL Server**:
tạo database `ltwgraphql`, sửa user/password trong `application-sqlserver.properties`, rồi chạy

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=sqlserver
```

Chạy test: `mvn test`

## Cấu trúc

```
src/main/java/vn/iotstar
├── entity/        Category, Product (JPA)
├── repository/    CategoryRepository, ProductRepository (Spring Data JPA, Page/Pageable)
├── service/       ICategoryService, IProductService + impl
├── model/         CategoryInput, ProductInput, PageResult
├── graphql/       ProductGraphQLController, CategoryGraphQLController (@QueryMapping, @MutationMapping,
│                  @SchemaMapping, @BatchMapping), GraphQLExceptionHandler
├── controller/    WebController (trả view Thymeleaf)
└── config/        DataSeeder (dữ liệu mẫu)
src/main/resources
├── graphql/schema.graphqls     schema GraphQL
├── templates/                  home.html, admin/products.html, admin/categories.html, fragments/layout.html
└── static/js/graphql-client.js hàm gql() gọi GraphQL bằng jQuery AJAX + phân trang
```

## Schema GraphQL (tóm tắt)

```graphql
type Query {
  productsSortedByPrice: [Product!]!
  productsByCategory(categoryId: ID!): [Product!]!
  productById(id: ID!): Product
  searchProducts(keyword: String, categoryId: ID, page: Int = 0, size: Int = 5,
                 sortBy: String = "id", direction: String = "DESC"): ProductPage!
  categories: [Category!]!
  categoryById(id: ID!): Category
  searchCategories(keyword: String, page: Int = 0, size: Int = 5): CategoryPage!
}
type Mutation {
  createProduct(product: ProductInput!): Product!
  updateProduct(id: ID!, product: ProductInput!): Product!
  deleteProduct(id: ID!): Boolean!
  createCategory(category: CategoryInput!): Category!
  updateCategory(id: ID!, category: CategoryInput!): Category!
  deleteCategory(id: ID!): Boolean!
}
```

## Ví dụ query (dán vào `/graphiql`)

```graphql
query {
  productsSortedByPrice { id title price category { name } }
}

query {
  searchProducts(keyword: "laptop", page: 0, size: 5, sortBy: "price", direction: "ASC") {
    totalElements totalPages content { id title price }
  }
}

mutation {
  createProduct(product: { title: "Laptop 6", quantity: 1, price: 12000000,
                           description: "Test", categoryId: "1" }) { id title }
}
```

## Gọi GraphQL bằng AJAX (trích `static/js/graphql-client.js`)

```js
function gql(query, variables) {
  return new Promise(function (resolve, reject) {
    $.ajax({
      url: contextPath + 'graphql', type: 'POST', contentType: 'application/json',
      data: JSON.stringify({ query: query, variables: variables || {} }),
      success: function (res) { res.errors ? reject(res.errors[0].message) : resolve(res.data); },
      error: function (xhr) { reject('Lỗi kết nối server (' + xhr.status + ')'); }
    });
  });
}
```
