# Release Notes

## Version 2.0.2 (Current)

### Release Information
- **Krista Service APIs Java**: 1.0.118
- **Global Catalog Version**: GC-2025.12.2

### Improvements

- **Java 21 Upgrade**: Migrated to Java 21 to leverage the latest language features and performance improvements
- **Documentation Enhancements**: Updated and improved documentation for better readability and comprehension
- **User Experience**: Improved error messages to provide clearer, more actionable feedback

## Version 2.0.1

### Release Information
- **Developer**: Avadh Dobariya
- **Krista Service APIs Java**: 1.0.94+
- **Global Catalog Version**: 1.0.44+
- **Appliance Release Version**: 3.3.1+
- **Java Version**: Java 21

### New Features
- ✅ Enhanced authentication support with improved token handling
- ✅ Better error handling and response formatting
- ✅ Improved file upload and download capabilities
- ✅ Enhanced XML payload processing
- ✅ Updated documentation with comprehensive guides

### Improvements
- 🔧 Better validation for URL parameters
- 🔧 Enhanced error messages for troubleshooting
- 🔧 Improved performance for large payloads
- 🔧 Better handling of SOAP envelope structures

### Bug Fixes
- 🐛 Fixed authentication header handling in certain scenarios
- 🐛 Resolved timeout issues with large file uploads
- 🐛 Improved XML parsing for complex SOAP responses

## Known Issues

### Issues
- **Media Server Support**: [KE-1566](https://antbrains.atlassian.net/browse/KE-1566) - Adding support for New Media Server

### Workarounds
- For media server issues, use alternative file handling methods until resolution

## Limitations

### XML Response Limitations
- **Type Element Restriction**: API responses containing `<type>Any Object</type>` in XML are not supported in conversation flows
- **Example of Unsupported Structure**:
  ```xml
  <Account>
    <type>update</type>
  </Account>
  ```
- **Workaround**: Use alternative response formats or modify service to avoid this structure

### General Limitations
- **Payload Size**: Maximum payload size is 10MB
- **Request Timeout**: Maximum request timeout is 30 seconds
- **File Types**: File upload support depends on service requirements
- **Authentication**: Limited to Basic Auth and Token-Based authentication methods

## Compatibility

### Supported Versions
- **Krista Platform**: 3.3.1 and above
- **Java Runtime**: Java 21
- **Service APIs**: 1.0.94 and above

### Browser Support
- All modern browsers supported for documentation viewing
- Extension functionality is server-side and browser-independent

## Migration Notes

### Upgrading from 2.0.1 to 2.0.2
- No breaking changes
- Enhanced features are backward compatible
- Review new documentation for improved usage patterns

### Configuration Changes
- No configuration changes required
- Existing authentication settings remain valid
- New features available immediately after upgrade

## Support

### Getting Help
- Review the comprehensive documentation in this extension
- Check troubleshooting sections for common issues
- Contact your system administrator for platform-specific issues

### Reporting Issues
- Document the specific operation and parameters used
- Include error messages and response details
- Provide service endpoint information (without sensitive data)

## Future Roadmap

### Planned Features
- Enhanced authentication methods
- Improved file handling capabilities
- Better error reporting and diagnostics
- Performance optimizations for large-scale operations

### Under Consideration
- OAuth 2.0 support
- Advanced XML transformation capabilities
- Batch operation support
- Enhanced monitoring and logging
