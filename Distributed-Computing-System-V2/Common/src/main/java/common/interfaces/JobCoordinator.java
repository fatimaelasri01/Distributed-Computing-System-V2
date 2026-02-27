package common.interfaces;

import java.util.List;

public interface JobCoordinator {
    List<Object> split(Object data, int n) throws Exception;
    Object merge(List<Object> results) throws Exception;
}