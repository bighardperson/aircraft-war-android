package edu.hitsz.record;

import java.util.List;

public interface DAO {
    List<Record> getLeaderBoard();

    long doAdd(Record record);

    int doDelete(Record record);
}
