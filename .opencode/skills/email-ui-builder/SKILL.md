---
name: email-ui-builder
description: Develop responsive, accessible, and email-client-compatible HTML email templates for transactional emails such as account verification, password resets, order confirmations, payment notifications, shipping updates and etc.
---

# Email Development Skill

## Purpose

Create professional, responsive, and reliable HTML email templates for application notifications.

Email templates must work across popular email clients, including Gmail, Outlook, and Apple Mail.

## 1. Design Principles

- Use a clean, modern, and professional design.
- Maintain consistent typography, spacing, colors, and visual hierarchy.
- Prioritize readability and clear messaging.
- Use a mobile first approach.
- Keep the design simple and avoid unnecessary decorative elements.
- Use clear and descriptive call-to-action buttons.
- Maintain consistent branding across all email templates.
- Follow the application's existing design system when available.

## 2. HTML Requirements

- Use semantic HTML where supported by email clients.
- Use table-based layouts for reliable email rendering.
- Use inline CSS for critical styling.
- Avoid relying on external stylesheets.
- Avoid JavaScript entirely.
- Avoid CSS features that have inconsistent email-client support.
- Set explicit widths, padding, and background colors where necessary.
- Include appropriate fallback styles.
- Ensure the email remains readable when images are disabled.
- Use absolute HTTPS URLs for external images and links.

## 3. Responsive Design

- Support mobile, tablet, and desktop email viewing.
- Use fluid container widths with a reasonable maximum width.
- Avoid horizontal scrolling.
- Ensure text and buttons remain readable on small screens.
- Make call-to-action buttons sufficiently large for touch interaction.
- Do not rely exclusively on media queries for responsive behavior.

## 4. Email Structure

Use a consistent structure:

1. Email wrapper/background.
2. Branded header or logo.
3. Main content section.
4. Primary call-to-action.
5. Alternative action URL when applicable.
6. Additional information or expiration notice.
7. Footer with copyright and support information.

Keep the content focused on the email's purpose.

## 5. Accessibility

- Use readable font sizes and sufficient color contrast.
- Provide meaningful alternative text for images.
- Do not communicate important information through color alone.
- Use descriptive link text.
- Ensure buttons have understandable labels.
- Keep content readable without images.

## 6. Security and Dynamic Content

- Never hardcode authentication tokens, passwords, or sensitive user information.
- Escape dynamic user-provided content before inserting it into HTML.
- Use secure HTTPS links.
- Never expose internal database identifiers.
- Ensure generated action URLs use trusted application configuration.
- Avoid putting sensitive information in URL query parameters.
- Use secure, expiring, single-use tokens for verification and password-reset emails.

## 7. Transactional Email Types

Support the following email templates:

### Account Emails
- Email verification.
- Welcome email.
- Password reset.
- Password change notification.

### Order Emails
- Order confirmation.
- Payment successful.
- Payment failed.
- Order cancellation.
- Order shipped.
- Order delivered.

### Account Notifications
- Account security notification.
- Email address changed.
- Important account updates.

Each email must have a clear subject, appropriate content, and relevant call-to-action.

## 8. Code Organization

- Keep email templates separate from application UI components.
- Use reusable layouts for shared headers, footers, and containers.
- Keep template-specific content in separate files.
- Avoid duplicating shared HTML structures.
- Use descriptive template filenames.
- Keep dynamic values separate from static HTML.

Example:

templates/
├── layouts/
│   └── email-layout.html
├── account/
│   ├── verification-email.html
│   ├── welcome-email.html
│   └── password-reset.html
└── orders/
    ├── order-confirmation.html
    ├── payment-success.html
    └── order-shipped.html

## 9. Testing Requirements

Before considering an email template complete:

- Test HTML rendering in Gmail.
- Test Outlook compatibility where possible.
- Test mobile responsiveness.
- Check for broken images and links.
- Verify dynamic content rendering.
- Verify long names and email addresses do not break layouts.
- Check that the email remains understandable when images are disabled.
- Validate all call-to-action destinations.

## 10. Development Rules

- Inspect existing project structure before creating files.
- Follow existing project naming conventions.
- Reuse existing email configuration and services.
- Do not introduce unnecessary dependencies.
- Do not modify package.json, lockfiles, or node_modules unless explicitly requested.
- Do not duplicate existing functionality.
- Do not remove existing functionality while refactoring.
- Keep implementation simple, maintainable, and easy to understand.

## 11. Expected Output

When developing an email template:

1. Identify the email's purpose.
2. Determine its required dynamic content.
3. Follow the existing branding and design system.
4. Implement the HTML template.
5. Ensure compatibility with email clients.
6. Test the rendering and dynamic content.
7. Report the files created or modified and any remaining limitations.