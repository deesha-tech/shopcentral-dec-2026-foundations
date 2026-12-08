/**
 * <b>infrastructure</b>: where the catalogue's data comes from. Today hard-coded values and the seed
 * files, read into memory at start-up; from CJ-13 PostgreSQL.
 *
 * <p>May depend on {@code domain} and {@code application}. Database and other technical types never leave
 * this package.
 */
package com.shopcentral.monolith.catalog.infrastructure;
