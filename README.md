# Soap Api Extension for Krista

1. [Overview](#overview)
## Overview

The SOAP API Extension is a Krista extension that enables seamless integration with SOAP-based web services. Built on Java 21, it provides a robust, layered architecture for executing HTTP operations (GET, POST, PUT, PATCH, DELETE) with comprehensive authentication, error handling, and XML processing capabilities.

### Key Architectural Principles
- **Layered Architecture**: Clear separation between presentation, business logic, and data access layers
- **Dependency Injection**: HK2-based dependency injection for loose coupling
- **Immutability**: Thread-safe attribute storage and configuration
- **Security-First**: XXE prevention, credential encryption, and secure HTTP communication
- **Extensibility**: Modular design allowing easy addition of new catalog requests

### Technology Stack
- **Language**: Java 21
- **HTTP Client**: OkHttp 3.x
- **XML Processing**: DOM Parser with XXE protection
- **Dependency Injection**: HK2 (Jersey)
- **JSON Processing**: Gson
- **REST Framework**: JAX-RS (Jersey)
- **Build Tool**: Gradle

---



## License

This project is licensed under the **GNU General Public License v3.0**.

```
Soap Api Extension for Krista
Copyright (C) 2025 Krista Software

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```

For the full license text, see the [LICENSE](LICENSE) file or visit https://www.gnu.org/licenses/gpl-3.0.html.
