package com.codecat.drop;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {

    Texture backgroundTexture;
    Texture bucketTexture;
    Texture dropTexture;
    Sound dropSound;
    Music music;
    SpriteBatch spriteBatch;
    FitViewport viewport;
    Sprite bucketSprite;
    Sprite bucketSprite2;
    Vector2 touchPos;
    Array<Sprite> dropSprites;
    float dropTimer; //затримка
    Rectangle manRectangle;
    Rectangle manRectangle2;
    Rectangle dropRectangle;
    int score = 0;
    int score2 = 0;
    BitmapFont font;
    BitmapFont font2;
    int dropCount;
    float dropX;
    float dropY;

    @Override
    public void create() {
        //текстури, газява і хрумки
        backgroundTexture = new Texture("background.png");
        bucketTexture = new Texture("man.png");
        dropTexture = new Texture("snizhka.png");
        //звуки
        dropSound = Gdx.audio.newSound(Gdx.files.internal("hurt.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("musika.mp3"));
        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(12,6);
        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(1, 1);
        bucketSprite2 = new Sprite(bucketTexture);
        bucketSprite2.setSize(1,1);
        touchPos = new Vector2();
        dropSprites = new Array<>();
        manRectangle2 = new Rectangle();
        manRectangle = new Rectangle();
        dropRectangle = new Rectangle();
        score = 0;
        font = new BitmapFont();
        font.setUseIntegerPositions(false);
        font.getData().setScale(0.02f);
        score2 = 0;
        font2 = new BitmapFont();
        font2.setUseIntegerPositions(false);
        font2.getData().setScale(0.02f);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        input();
        logic();
        draw();
    }

    public void input() {
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        float speed = 4f;
        float delta = Gdx.graphics.getDeltaTime();

        //тут сетрлки
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            bucketSprite.translateX(speed * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            bucketSprite.translateX(-speed * delta);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            bucketSprite2.translateX(speed * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            bucketSprite2.translateX(-speed * delta);
        }

        if (Gdx.input.isTouched(0)) {
            //пальца без сальси пж
            touchPos.set(Gdx.input.getX(0), Gdx.input.getY(0));
            viewport.unproject(touchPos);
            if (touchPos.x <= worldWidth / 2) {
                bucketSprite.setCenterX(touchPos.x);
            }
        }
        if (Gdx.input.isTouched(1)) {
            //пальца без сальси пж
            touchPos.set(Gdx.input.getX(1), Gdx.input.getY(1));
            viewport.unproject(touchPos);
            if (touchPos.x >= worldWidth / 2) {

                bucketSprite2.setCenterX(touchPos.x);
            }
        }
    }

    private void createDropLet(){
        //розмір
        float dropWidth = 1;
        float dropHeight = 1;
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        Sprite dropSprite = new Sprite(dropTexture);

        dropSprite.setSize(dropHeight,dropWidth);
        dropSprite.setX(0);
        dropSprite.setX(MathUtils.random(0, worldWidth/2 - dropWidth));
        dropSprite.setY(worldHeight);

        dropSprites.add(dropSprite);
        dropSprite = new Sprite(dropTexture);
    }

    private void logic() {
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        float bucketWidth = bucketSprite.getWidth();
        float bucketHeight = bucketSprite.getHeight();

        float bucketWidth2 = bucketSprite2.getWidth();
        float bucketHeight2 = bucketSprite2.getHeight();

        bucketSprite.setX(MathUtils.clamp(bucketSprite.getX(), 0, worldWidth/2 - bucketWidth));
        bucketSprite2.setX(MathUtils.clamp(bucketSprite2.getX(),worldWidth/2,worldWidth - bucketWidth2));

        float delta = Gdx.graphics.getDeltaTime();

        manRectangle.set(bucketSprite.getX(), bucketSprite.getY(), bucketWidth, bucketHeight);
        manRectangle2.set(bucketSprite2.getX(), bucketSprite2.getY(), bucketWidth2, bucketHeight2);

        for (int i = dropSprites.size - 1; i >= 0; i--) {
            Sprite dropSprite = dropSprites.get(i);
            float dropWidth = dropSprite.getWidth();
            float dropHeight = dropSprite.getHeight();

            dropSprite.translateY(-2f * delta);
            dropRectangle.set(dropSprite.getX(), dropSprite.getY(), dropWidth, dropHeight);

            if (dropSprite.getY() < -dropHeight) dropSprites.removeIndex(i);
            else if (manRectangle.overlaps(dropRectangle)) {
                dropSprites.removeIndex(i);
                score += 1;
                dropSound.play();
                music.play();
            }
        }

        dropTimer += delta;
        if (dropTimer > 1f) {
            dropTimer = 0;
            createDropLet();
        }
    }

    public void draw() {
            ScreenUtils.clear(Color.BLACK);
            viewport.apply();
            spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
            spriteBatch.begin();

            float worldWidth = viewport.getWorldWidth();
            float worldHeight = viewport.getWorldHeight();

            spriteBatch.draw(backgroundTexture, 0, 0, worldWidth, worldHeight);
            bucketSprite.draw(spriteBatch);
            bucketSprite2.draw(spriteBatch);

            for (Sprite dropSprites : dropSprites){
                dropSprites.draw(spriteBatch);
            }

            font.draw(spriteBatch,"Score: " + score, 0,worldHeight);
        font.draw(spriteBatch,"Score: " + score, 4,worldHeight);
            spriteBatch.end();
    }



    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void dispose() {
        // Destroy application's resources here.
    }
}
