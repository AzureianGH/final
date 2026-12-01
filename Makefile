SRCS = $(wildcard *.java)
OBJ = obj
CLASSES = $(patsubst %.java,$(OBJ)/%.class, $(SRCS))
JAR = Program.jar
CP = lib/*

all: clean $(JAR)

$(JAR):
	mkdir -p $(OBJ)
	javac --module-path lib/ --add-modules javafx.controls,javafx.swing -cp "$(CP)" -d $(OBJ) $(SRCS)
	jar --create --file $(JAR) --main-class Tiny -C $(OBJ) .

run: $(JAR)
	java --module-path lib/ --add-modules javafx.controls,javafx.swing --enable-native-access=javafx.graphics -cp "$(JAR):$(CP)" Tiny $(ARGS)

clean:
	rm -rf $(OBJ) $(JAR)

clean-objs:
	rm -rf $(OBJ)