package jp.co.f1.spring.bms.dao;

import java.util.ArrayList;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import org.springframework.stereotype.Repository;

import jp.co.f1.spring.bms.entity.Book;

//データベースのやりとり
@Repository
public class BookDao {

    // エンティティマネージャー（データベースの操作）
    private EntityManager entityManager;

    // クエリ生成用インスタンス（SQLのこと）
    private CriteriaBuilder builder;

    // クエリ実行用インスタンス（SQLのこと）
    private CriteriaQuery<Book> query;

    // 検索されるエンティティのルート（rootはbookinfoのスタート地点で、ユーザー名ではない）
    private Root<Book> root;

    /**
     * コンストラクタ（DB接続準備）
     */
    public BookDao(EntityManager entityManager) {
        // EntityManager取得
        this.entityManager = entityManager;
        // クエリ生成用インスタンス
        builder = entityManager.getCriteriaBuilder();
        // クエリ実行用インスタンス
        query = builder.createQuery(Book.class);
        // 検索されるエンティティのルート
        root = query.from(Book.class);
    }

    /**
     * 書籍情報検索
     * @param String isbn
     * @param String title
     * @param String price
     * @return ArrayList<Book> book_list
     */
    public ArrayList<Book> find(String isbn, String title, String price) {
        // SELECT句設定
        query.select(root);

        /*
         *  WHERE句設定。whereメソッドの戻り値がpredicate型。
         *  predicateは括弧内の条件式の型の内容ができる。
         *  builderは条件式を作るためのもの。
         */
        query.where(
            builder.like(root.get("isbn"), "%" + isbn + "%"),
            builder.like(root.get("title"), "%" + title + "%"),
            builder.like(root.get("price"), "%" + price + "%")
        );

        // クエリ実行
        return (ArrayList<Book>)entityManager.createQuery(query).getResultList();
    }

}
	