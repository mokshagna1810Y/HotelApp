#!/bin/bash
# ─────────────────────────────────────────────────────────
#  Grand Vista Hotel Management System — Build & Run Script
# ─────────────────────────────────────────────────────────
# Requirements:
#   JDK 11+  AND  JavaFX SDK (11+)
#
# Download JavaFX SDK from: https://gluonhq.com/products/javafx/
# Extract it and set JAVAFX_LIB below.

JAVAFX_LIB="/path/to/javafx-sdk/lib"   # <-- UPDATE THIS PATH

SRC="src"
OUT="out"
MAIN="hotel.HotelApp"

echo "Compiling..."
mkdir -p $OUT
javac --module-path "$JAVAFX_LIB" \
      --add-modules javafx.controls,javafx.fxml \
      -sourcepath $SRC \
      -d $OUT \
      $SRC/hotel/*.java

if [ $? -ne 0 ]; then
    echo "Compilation failed."
    exit 1
fi

echo "Running Hotel Management System..."
java --module-path "$JAVAFX_LIB" \
     --add-modules javafx.controls,javafx.fxml \
     -cp $OUT \
     $MAIN