package com.spring.store.colors;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// app.colors.per-item=false (default): every item comes in the in-stock colors from the "colors" table.
// app.colors.per-item=true: each item only comes in its own colors (table item_color), the original behaviour.
@ConfigurationProperties("app.colors")
public record ColorSettings(@DefaultValue("false") boolean perItem) {
}
