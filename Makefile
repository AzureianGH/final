SRCS = $(wildcard *.java)
OBJ = obj
CLASSES = $(patsubst %.java,$(OBJ)/%.class, $(SRCS))
JAR = Program.jar
CP = lib/*

ifeq ($(OS),Windows_NT)
	SEP = ;
else
	SEP = :
endif

all: clean $(JAR)

$(JAR): $(SRCS)
	mkdir -p $(OBJ)
	javac --module-path lib/ --add-modules javafx.controls,javafx.swing -cp "$(CP)" -d $(OBJ) $(SRCS)
	jar --create --file $(JAR) --main-class Tiny -C $(OBJ) .

run: $(JAR)
	java --module-path lib/ --add-modules javafx.controls,javafx.swing --enable-native-access=javafx.graphics --sun-misc-unsafe-memory-access=allow -cp "$(JAR)$(SEP)$(CP)" Tiny $(ARGS)

clean:
	rm -rf $(OBJ) $(JAR)

clean-objs:
	rm -rf $(OBJ)