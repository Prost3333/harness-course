package com.harness.tool;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class FileStateCache {

    private record FileState(String content, long timestamp) {
    }

    private final Map<Path, FileState> states=new ConcurrentHashMap<>();

    public  void remember(Path file){
        Path key=file.normalize();
        try {
            states.put(key,new FileState(Files.readString(file),modifiedAt(file)));
        }catch (IOException e){
            states.remove(key);
        }


    }

    public @Nullable FileState get (Path file){
        return  states.get(file.normalize());
    }

    public @Nullable String whyCannotWrite(Path file){
        if (!Files.exists(file)){
            return  null;
        }
        FileState know = get(file);
        if (know==null){
            return "файл не был прочитан. Прочитай его инструментом Read и повтори отправку";
        }
        if (modifiedAt(file)> know.timestamp() && !sameContentOnDisk(file,know)){
            return "файл изменился с момента чтения. Прочитай его инструментом Read заново и повтори отправку";
        }
        return null;
    }
    private  boolean sameContentOnDisk(Path file, FileState know){
        try {
            return Files.readString(file).equals(know.content());
        }catch (IOException cannotRead){
            return  false;
        }
    }

    private final long modifiedAt(Path file){
        try{
            return Files.getLastModifiedTime(file).toMillis();
        }catch (IOException cannotRead){
            return 0L;
        }
    }
}
