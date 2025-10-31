# Android MVVM Clean Architecture Template

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-blue.svg)](https://kotlinlang.org)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-orange.svg)](https://developer.android.com/jetpack/guide)
[![DI](https://img.shields.io/badge/DI-Dagger%20Hilt-red.svg)](https://dagger.dev/hilt/)

## Overview

This project demonstrates modern Android development practices including offline-first architecture, reactive programming, and comprehensive error handling.

### Key Features
- **Offline-First Architecture** - Data persistence with Room database
- **Reactive Programming** - Kotlin Coroutines + Flow
- **Pagination** - Efficient data loading with Paging 3
- **Dependency Injection** - Dagger Hilt for modular architecture
- **Error Handling** - Comprehensive state management
- **Data Binding** - Declarative UI with Android Data Binding
- **Clean Architecture** - Separation of concerns across layers

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  Activity   │  │  ViewModel  │  │     Adapter         │  │
│  │             │  │             │  │                     │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │   Models    │  │  Use Cases  │  │   Repository        │  │
│  │             │  │             │  │   Interface         │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      DATA LAYER                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  Repository │  │   Remote    │  │       Local         │  │
│  │    Impl     │  │ Data Source │  │   Data Source       │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

## Module Structure

### **Presentation Layer** (`presentation/`)
Handles UI logic and user interactions

#### **UI Components** (`presentation/ui/`)
- **`MainActivity.kt`**
  - Entry point of the application
  - Sets up RecyclerView with LinearLayoutManager
  - Observes ViewModel state changes
  - Handles loading states and error scenarios
  - Uses Data Binding for declarative UI updates

- **`ProductViewModel.kt`**
  - Manages UI-related data and state
  - Coordinates between UI and business logic
  - Implements reactive streams with StateFlow
  - Handles configuration changes automatically
  - Provides clean separation between UI and business logic

#### **Adapters** (`presentation/adapter/`)
- **`ProductAdapter.kt`**
  - PagingDataAdapter for efficient list rendering
  - Implements DiffUtil for optimal RecyclerView updates
  - Uses ViewBinding for type-safe view references
  - Handles item click events and data binding

### **Domain Layer** (`domain/`)
Contains business logic and entities (framework-independent)

#### **Models** (`domain/model/`)
- **`Product.kt`**
  - Pure Kotlin data class representing business entity
  - No Android framework dependencies
  - Immutable data structure
  - Single source of truth for product representation

#### **Repository Contracts** (`domain/repository/`)
- **`ProductRepository.kt`**
  - Abstract interface defining data operations
  - Enables dependency inversion principle
  - Facilitates unit testing with mock implementations
  - Defines contract for data access without implementation details

#### **Use Cases** (`domain/usecase/`)
- **`GetProductsUseCase.kt`**
  - Encapsulates product retrieval business logic
  - Single responsibility: fetching paginated products
  - Reusable across different UI components
  - Testable business logic isolation

- **`RefreshProductsUseCase.kt`**
  - Handles product data refresh operations
  - Manages cache invalidation logic
  - Coordinates between remote and local data sources
  - Implements retry mechanisms and error handling

### **Data Layer** (`data/`)
Manages data sources and implements repository pattern

#### **Repository Implementation** (`data/repository/`)
- **`ProductRepositoryImpl.kt`**
  - Concrete implementation of ProductRepository interface
  - Coordinates between remote API and local database
  - Implements caching strategy (offline-first approach)
  - Handles data synchronization and conflict resolution
  - Provides unified data access point

#### **Remote Data Source** (`data/remote/`)
- **`ApiService.kt`**
  - Retrofit interface for REST API communication
  - Defines HTTP endpoints and request/response mapping
  - Handles network timeouts and retry policies
  - Supports coroutines for asynchronous operations

- **`dto/ProductDto.kt`**
  - Data Transfer Objects for API responses
  - Handles JSON serialization/deserialization
  - Maps external API structure to internal domain models
  - Provides null safety and data validation

#### **Local Data Source** (`data/local/`)
- **`AppDatabase.kt`**
  - Room database configuration and setup
  - Defines database version and migration strategies
  - Configures type converters for complex data types
  - Implements database creation and access patterns

- **`ProductDao.kt`**
  - Data Access Object for database operations
  - Provides PagingSource for efficient data loading
  - Implements CRUD operations with SQL queries
  - Supports reactive data streams with Flow

- **`entity/ProductEntity.kt`**
  - Room entity representing database table structure
  - Includes type converters for complex data types
  - Maps between database and domain representations
  - Handles data persistence and retrieval

### **Dependency Injection** (`di/`)
Manages object creation and dependency resolution

#### **`NetworkModule.kt`**
- **Purpose**: Provides network-related dependencies
- **Components**:
  - `OkHttpClient` with logging interceptor
  - `Retrofit` instance with base URL configuration
  - `ApiService` implementation
- **Configuration**:
  - Connection timeouts (30s)
  - Read/write timeouts
  - HTTP logging for debugging
  - JSON converter setup

#### **`DatabaseModule.kt`**
- **Purpose**: Provides database-related dependencies
- **Components**:
  - `AppDatabase` instance with Room configuration
  - `ProductDao` from database
- **Configuration**:
  - Database name and version
  - Fallback to destructive migration
  - Application context injection

#### **`RepositoryModule.kt`**
- **Purpose**: Binds repository interfaces to implementations
- **Pattern**: Uses `@Binds` for interface-implementation mapping
- **Benefits**: Enables dependency inversion and testability
- **Scope**: Singleton for shared repository instance

### **Utilities** (`utils/`)
Shared utility classes and extensions

#### **`Resource.kt`**
- **Purpose**: Wrapper class for handling different states
- **States**:
  - `Success<T>`: Successful operation with data
  - `Error<T>`: Failed operation with error message
  - `Loading<T>`: Ongoing operation indicator
- **Benefits**: Consistent error handling across the app
- **Usage**: ViewModel state management and UI updates

## Data Flow Architecture

### **Request Flow**
```
User Action → Activity → ViewModel → UseCase → Repository → DataSource
```

### **Response Flow**
```
DataSource → Repository → UseCase → ViewModel → Activity → UI Update
```

### **Detailed Flow Example**
1. **User opens app** → `MainActivity.onCreate()`
2. **ViewModel initialization** → `ProductViewModel.init()`
3. **Refresh trigger** → `RefreshProductsUseCase.invoke()`
4. **Repository coordination** → `ProductRepositoryImpl.refreshProducts()`
5. **API call** → `ApiService.getProducts()`
6. **Data mapping** → `ProductDto.toDomain()`
7. **Database storage** → `ProductDao.insertProducts()`
8. **UI update** → `MainActivity.observeProducts()`

## Technologies Used

- **Kotlin** - Primary programming language
- **Coroutines & Flow** - Asynchronous programming
- **Dagger Hilt** - Dependency injection
- **Room** - Local database
- **Retrofit** - Network communication
- **Paging 3** - Efficient data loading
- **Data Binding** - Declarative UI
- **ViewModel & LiveData** - UI state management
- **OkHttp** - HTTP client with logging



