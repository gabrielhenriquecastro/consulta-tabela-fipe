package dev.gabriel.consultatabelafipe.service;

import java.util.List;

public interface IConvertData {
    <T> T obtainData(String json, Class<T> targetType);

    <T> List<T> obtainList(String json, Class<T> targetType);
}
