JAVAC = javac
JAVA = java
SRC = src
OUT = out

all: compile

compile:
	mkdir -p $(OUT)
	$(JAVAC) -d $(OUT) -source 17 -target 17 $(SRC)/*.java

run: compile
	$(JAVA) -cp $(OUT) Main $(INPUT) $(OUTPUT)

clean:
	rm -rf $(OUT)

.PHONY: all compile run clean
