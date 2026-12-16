package raisetech.StudentManagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import raisetech.StudentManagement.controller.converter.StudentConverter;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository repository;

  @Mock
  private StudentConverter converter;

  private StudentService sut;

  @BeforeEach
  void before() {
    sut = new StudentService(repository, converter);
  }

  @Test
  void 受講生詳細の一覧検索_リポジトリとコンバーターの処理が適切に呼び出せていること() {
    // Mock化 Stub
    // Mockito
    // 事前準備
    List<Student> studentList =new ArrayList<>();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    when(repository.search()).thenReturn(studentList);
    when(repository.searchStudentCoursesList()).thenReturn(studentCourseList);

    // 実行
    List<StudentDetail> actual = sut.searchStudentList();

    List<Student> test = List.of(new Student());

    //検証
    verify(repository, times(1)).search();
    verify(repository, times(1)).searchStudentCoursesList();
    verify(converter, times(1)).convertStudentDetails(studentList, studentCourseList);

    // 後処理
    // ここでDBをもとに戻す。
  }

  @Test
  void 受講生詳細検索_IDに紐づく受講生とコース情報が取得できていること() {
    // 事前準備
    String id = "1";
    Student student = new Student();
    student.setId(id);
    List<StudentCourse> studentCourseList = new ArrayList<>();

    when(repository.searchStudent(id)).thenReturn(student);

    when(repository.searchStudentCourse(id)).thenReturn(studentCourseList);

    // 実行
    StudentDetail actual = sut.searchStudent(id);

    //検証
    verify(repository, times(1)).searchStudent(id);
    verify(repository, times(1)).searchStudentCourse(id);
    assertEquals(student, actual.getStudent());
    assertEquals(studentCourseList,actual.getStudentCourseList());
  }

  @Test
  void 受講生詳細の登録_リポジトリの登録処理が適切に呼び出せていること() {
    // 事前準備
    Student student = new Student();
    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList= List.of(studentCourse);
    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // 実行
    sut.registerStudent(studentDetail);

    //検証
    verify(repository, times(1)).registerStudent(student);
    verify(repository, times(1)).registerStudentCourses(studentCourse);
  }

  @Test
  void 受講生詳細の更新_リポジトリの更新処理が適切に呼び出せていること() {
    // 事前準備
    Student student = new Student();
    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList= List.of(studentCourse);
    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // 実行
    sut.updateStudent(studentDetail);

    //検証
    verify(repository, times(1)).updateStudent(student);
    verify(repository, times(1)).updateStudentCourse(studentCourse);
  }

  @Test
  void 受講生コース情報の初期設定_受講生IDto開始終了日が正しく設定されていること() {
    // 事前準備
    String studentId = "99";
    Student student = new Student();
    student.setId(studentId);
    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList= List.of(studentCourse);
    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // 実行
    sut.registerStudent(studentDetail);

    //検証
    ArgumentCaptor<StudentCourse>captor = ArgumentCaptor.forClass(StudentCourse.class);
    verify(repository, times(1)).registerStudentCourses(captor.capture());
    StudentCourse actual = captor.getValue();

    assertEquals(studentId, actual.getStudentId());
    assertNotNull(actual.getStartDate());
    assertEquals(actual.getStartDate().plusYears(1),actual.getEndDate());
  }
}